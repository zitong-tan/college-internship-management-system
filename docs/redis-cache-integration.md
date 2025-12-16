# Redis 缓存集成文档

## 概述

本系统已集成 Redis 缓存,用于提升系统性能和实现 JWT token 主动失效机制。

## 缓存策略

### 1. JWT Token 缓存

**目的**: 实现 token 主动失效,支持用户登出功能

**缓存键**: `jwt:token:{username}`

**过期时间**: 24小时

**使用场景**:
- 用户登录时,将 token 存入 Redis
- 用户登出时,从 Redis 删除 token
- 请求认证时,验证 token 是否在 Redis 中

**实现位置**:
- `AuthServiceImpl.login()` - 缓存 token
- `AuthServiceImpl.logout()` - 删除 token
- `JwtAuthenticationFilter` - 验证 token

### 2. 用户信息缓存

**目的**: 减少数据库查询,提升用户信息获取性能

**缓存键**: `user:info:{userId}`

**过期时间**: 30分钟

**使用场景**:
- 获取用户信息时,优先从缓存读取
- 更新用户信息时,清除并更新缓存
- 修改密码时,清除缓存

**实现位置**:
- `UserServiceImpl.getUserProfile()` - 读取缓存
- `UserServiceImpl.updateProfile()` - 更新缓存
- `UserServiceImpl.updatePassword()` - 清除缓存

### 3. 字典数据缓存

**目的**: 缓存学院、专业、行业等基础数据,减少数据库查询

**缓存键**:
- 学院列表: `dict:colleges`
- 专业列表: `dict:majors:{collegeId}` (collegeId 为 null 时使用 "all")
- 行业列表: `dict:industries`

**过期时间**: 24小时

**使用场景**:
- 获取字典数据时,优先从缓存读取
- 字典数据变更时,清除相关缓存

**实现位置**:
- `DictionaryServiceImpl.getColleges()` - 缓存学院列表
- `DictionaryServiceImpl.getMajors()` - 缓存专业列表
- `DictionaryServiceImpl.getIndustries()` - 缓存行业列表

## 缓存服务接口

### CacheService

提供统一的缓存操作接口:

```java
public interface CacheService {
    // JWT Token 缓存
    void cacheToken(String username, String token);
    String getCachedToken(String username);
    void evictToken(String username);
    boolean isTokenValid(String username, String token);
    
    // 用户信息缓存
    void cacheUserInfo(Long userId, UserInfoResponse userInfo);
    UserInfoResponse getCachedUserInfo(Long userId);
    void evictUserInfo(Long userId);
    
    // 字典数据缓存
    void cacheColleges(List<CollegeResponse> colleges);
    List<CollegeResponse> getCachedColleges();
    void cacheMajors(String collegeId, List<MajorResponse> majors);
    List<MajorResponse> getCachedMajors(String collegeId);
    void cacheIndustries(List<IndustryResponse> industries);
    List<IndustryResponse> getCachedIndustries();
    void evictAllDictionaries();
}
```

## Redis 配置

### application.yml 配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your_password
      database: 0
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: -1ms
      timeout: 3000ms
```

### RedisConfig 配置类

- 配置 RedisTemplate
- 使用 Jackson2JsonRedisSerializer 序列化 value
- 使用 StringRedisSerializer 序列化 key

## 缓存过期策略

| 缓存类型 | 过期时间 | 说明 |
|---------|---------|------|
| JWT Token | 24小时 | 与 token 有效期一致 |
| 用户信息 | 30分钟 | 平衡性能和数据一致性 |
| 字典数据 | 24小时 | 基础数据变更频率低 |

## 缓存更新策略

### Cache-Aside Pattern (旁路缓存)

本系统采用 Cache-Aside 模式:

1. **读取数据**:
   - 先查询缓存
   - 缓存命中,直接返回
   - 缓存未命中,查询数据库,写入缓存,返回数据

2. **更新数据**:
   - 先更新数据库
   - 删除或更新缓存

## 性能优化建议

### 1. 缓存预热

系统启动时,可以预加载常用数据到缓存:

```java
@PostConstruct
public void warmUpCache() {
    // 预加载学院、专业、行业数据
    dictionaryService.getColleges();
    dictionaryService.getMajors(null);
    dictionaryService.getIndustries();
}
```

### 2. 缓存监控

建议监控以下指标:
- 缓存命中率
- 缓存大小
- Redis 连接数
- 响应时间

### 3. 缓存雪崩防护

- 设置不同的过期时间,避免大量缓存同时失效
- 使用互斥锁防止缓存击穿
- 实现降级策略

## 注意事项

1. **数据一致性**: 更新数据库后及时清除或更新缓存
2. **缓存穿透**: 对于不存在的数据,可以缓存空值
3. **缓存击穿**: 对于热点数据,使用互斥锁保护
4. **内存管理**: 定期清理过期缓存,避免内存溢出
5. **序列化**: 确保缓存对象可序列化

## 测试建议

### 单元测试

测试缓存服务的基本功能:
- 缓存写入和读取
- 缓存过期
- 缓存删除

### 集成测试

测试缓存与业务逻辑的集成:
- 用户登录/登出流程
- 用户信息查询和更新
- 字典数据查询

### 性能测试

测试缓存对性能的提升:
- 对比有缓存和无缓存的响应时间
- 测试高并发场景下的缓存性能

## 故障排查

### 常见问题

1. **Redis 连接失败**
   - 检查 Redis 服务是否启动
   - 检查配置文件中的连接信息
   - 检查网络连接和防火墙设置

2. **缓存未生效**
   - 检查缓存键是否正确
   - 检查过期时间设置
   - 查看日志确认缓存操作

3. **序列化错误**
   - 确保缓存对象实现 Serializable
   - 检查 Jackson 配置
   - 查看错误日志

## 扩展建议

### 1. 分布式缓存

如果需要多实例部署,Redis 已经支持分布式缓存。

### 2. 缓存注解

可以使用 Spring Cache 注解简化缓存操作:

```java
@Cacheable(value = "user:info", key = "#userId")
public UserInfoResponse getUserProfile(Long userId) {
    // ...
}

@CacheEvict(value = "user:info", key = "#userId")
public void updateProfile(Long userId, UpdateProfileRequest request) {
    // ...
}
```

### 3. 多级缓存

可以结合本地缓存(如 Caffeine)和 Redis 实现多级缓存。

## 总结

Redis 缓存集成已完成,主要功能包括:

✅ JWT token 缓存和主动失效
✅ 用户信息缓存
✅ 字典数据缓存
✅ 统一的缓存服务接口
✅ 合理的过期策略

系统性能将得到显著提升,特别是在高并发场景下。
