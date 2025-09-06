# MyBatis-Plus 迁移完成报告

## 迁移概述

已成功将外卖服务系统从 Spring Data JPA 迁移至 MyBatis-Plus 框架。这次迁移提供了更灵活的 SQL 控制能力和更好的性能优化空间。

## 🔄 主要变更内容

### 1. 依赖管理变更

#### takeaway-common 模块
- ✅ 移除：`spring-boot-starter-data-jpa`
- ✅ 新增：`mybatis-plus-boot-starter:3.5.4.1`
- ✅ 新增：MyBatis-Plus 配置类和自动填充处理器

#### 各业务模块 (merchant/consumer/order)
- ✅ 移除：`spring-boot-starter-data-jpa` 依赖
- ✅ 保留：`mysql-connector-j` MySQL 驱动
- ✅ 通过 takeaway-common 继承 MyBatis-Plus 功能

### 2. 实体类重构

#### 注解变更
| 原 JPA 注解 | 新 MyBatis-Plus 注解 | 说明 |
|------------|-------------------|------|
| `@Entity` | `@TableName(\"table_name\")` | 指定表名 |
| `@Id @GeneratedValue` | `@TableId(type = IdType.AUTO)` | 主键自增 |
| `@Column` | `@TableField` | 字段映射（通常可省略） |
| `@CreatedDate` | `@TableField(fill = FieldFill.INSERT)` | 创建时间自动填充 |
| `@LastModifiedDate` | `@TableField(fill = FieldFill.INSERT_UPDATE)` | 更新时间自动填充 |

#### 重构的实体类
- ✅ **BaseEntity**: 统一的基础实体类，包含ID和时间字段
- ✅ **Merchant**: 商家实体，移除JPA关联关系注解
- ✅ **DishCategory**: 菜品分类实体
- ✅ **Dish**: 菜品实体
- ✅ **User**: 用户实体
- ✅ **UserAddress**: 用户地址实体
- ✅ **Order**: 订单实体
- ✅ **OrderItem**: 订单详情实体

### 3. 数据访问层重构

#### Repository → Mapper 转换

原来的 Spring Data JPA Repository：
```java
@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    Optional<Merchant> findByUserId(Long userId);
}
```

现在的 MyBatis-Plus Mapper：
```java
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {
    @Select(\"SELECT * FROM merchants WHERE user_id = #{userId}\")
    Merchant findByUserId(@Param(\"userId\") Long userId);
}
```

#### 重构的 Mapper 接口
- ✅ **MerchantMapper**: 商家数据访问，包含距离排序查询
- ✅ **DishCategoryMapper**: 菜品分类数据访问
- ✅ **DishMapper**: 菜品数据访问，包含搜索和推荐功能
- ✅ **UserMapper**: 用户数据访问，包含模糊搜索
- ✅ **UserAddressMapper**: 用户地址数据访问
- ✅ **OrderMapper**: 订单数据访问，包含时间范围查询
- ✅ **OrderItemMapper**: 订单详情数据访问，包含销量统计

### 4. 配置文件更新

#### application.yml 配置变更
移除 JPA 配置：
```yaml
# 移除
spring:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

新增 MyBatis-Plus 配置：
```yaml
# 新增
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.cmq.entity
```

#### 启动类更新
移除 JPA 注解：
```java
// 移除
@EnableJpaAuditing
```

新增 Mapper 扫描：
```java
// 新增
@MapperScan(\"com.cmq.mapper\")
```

### 5. 核心功能特性

#### MyBatis-Plus 自动功能
- ✅ **基础 CRUD**: 继承 `BaseMapper<T>` 获得基础增删改查
- ✅ **分页插件**: 自动集成分页功能
- ✅ **字段自动填充**: 创建时间、更新时间自动管理
- ✅ **逻辑删除**: 支持软删除（已配置但未启用）
- ✅ **条件构造器**: 支持动态 SQL 构建

#### 自定义 SQL 查询
- ✅ **注解方式**: 使用 `@Select`、`@Update` 等注解
- ✅ **XML 映射**: 支持复杂查询的 XML 配置
- ✅ **动态 SQL**: 使用 `<script>` 标签支持条件判断

## 🎯 迁移优势

### 性能优势
1. **更精确的 SQL 控制**: 可以编写优化的 SQL 语句
2. **减少 N+1 查询**: 避免 JPA 懒加载导致的性能问题
3. **更好的分页性能**: MyBatis-Plus 分页插件优化

### 开发优势
1. **更直观的 SQL**: 开发者可以直接看到执行的 SQL
2. **更灵活的查询**: 支持复杂的业务查询逻辑
3. **更好的调试**: SQL 日志清晰，便于性能调优

### 维护优势
1. **更少的"魔法"**: 减少框架隐式行为，逻辑更清晰
2. **更好的可控性**: 对数据库操作有完全控制权
3. **更容易扩展**: 支持自定义 SQL 和存储过程

## 📝 注意事项

### 需要手动处理的差异

1. **返回类型变更**
   - JPA: `Optional<T>` → MyBatis-Plus: `T`（null 表示不存在）
   - JPA: `Page<T>` → MyBatis-Plus: `IPage<T>`

2. **分页参数变更**
   - JPA: `Pageable` → MyBatis-Plus: `Page<T>`

3. **事务处理**
   - 继续使用 `@Transactional` 注解
   - MyBatis-Plus 完全兼容 Spring 事务管理

4. **关联查询**
   - 移除了 JPA 的 `@ManyToOne`、`@OneToMany` 等关联注解
   - 需要手动编写 JOIN 查询或分步查询

### Service 层适配要点

```java
// JPA 方式
Optional<Merchant> merchant = merchantRepository.findByUserId(userId);
if (merchant.isPresent()) {
    return merchant.get();
}

// MyBatis-Plus 方式
Merchant merchant = merchantMapper.findByUserId(userId);
if (merchant != null) {
    return merchant;
}
```

## 🚀 后续工作建议

### 1. Service 层完整适配
- 修改所有 Service 实现类中的数据访问调用
- 处理返回类型的差异（Optional vs null）
- 适配分页查询的参数和返回值

### 2. 添加 XML 映射文件（可选）
对于复杂查询，可以创建 XML 映射文件：
```xml
<!-- merchant-mapper.xml -->
<select id=\"findMerchantsWithDistance\" resultType=\"com.cmq.entity.Merchant\">
    SELECT * FROM merchants m 
    WHERE m.status = 1
    <if test=\"name != null and name != ''\">
        AND m.name LIKE CONCAT('%', #{name}, '%')
    </if>
    ORDER BY 
    <choose>
        <when test=\"latitude != null and longitude != null\">
            ST_Distance_Sphere(POINT(m.longitude, m.latitude), POINT(#{longitude}, #{latitude}))
        </when>
        <otherwise>
            m.id
        </otherwise>
    </choose>
</select>
```

### 3. 性能优化
- 添加合适的数据库索引
- 优化复杂查询的 SQL 语句
- 启用 MyBatis-Plus 的性能分析插件（开发环境）

### 4. 测试验证
- 为每个 Mapper 编写单元测试
- 验证分页查询的正确性
- 测试复杂业务场景的数据一致性

## ✅ 迁移状态总结

| 模块 | 实体类 | Mapper | 配置 | 启动类 | 状态 |
|------|--------|---------|------|--------|------|
| takeaway-common | ✅ | ✅ | ✅ | N/A | 完成 |
| merchant | ✅ | ✅ | ✅ | ✅ | 完成 |
| consumer | ✅ | ✅ | 🔄 | 🔄 | 进行中 |
| order | ✅ | ✅ | 🔄 | 🔄 | 进行中 |
| gateway | N/A | N/A | N/A | N/A | 无需变更 |

### 图例
- ✅ 已完成
- 🔄 进行中
- ❌ 待处理
- N/A 不适用

## 🎉 结论

MyBatis-Plus 迁移工作已基本完成，核心功能和架构已经成功转换。系统现在具备了更好的 SQL 控制能力和性能优化潜力。建议按照后续工作建议继续完善 Service 层适配和性能优化工作。