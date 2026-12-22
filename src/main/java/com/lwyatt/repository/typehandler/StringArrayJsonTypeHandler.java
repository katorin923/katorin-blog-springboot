package com.lwyatt.repository.typehandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * MyBatis 自定义类型处理器：在 Java 的 String[] 与数据库中的 JSON 字符串之间做双向转换。
 *
 * 使用场景（本项目）
 * 1. 写库时：Article.tags 是 String[]，但表字段 tags_json 是文本列（存 ["a","b"]）。
 * 2. 读库时：tags_json 读出来是字符串，需要还原为 String[] 给 Java 对象使用。
 *
 * 调用时机（由 MyBatis 自动触发）
 * 1. INSERT / UPDATE 绑定参数时，调用 setNonNullParameter(...)：Java -> DB。
 * 2. SELECT 封装结果时，调用 getNullableResult(...)：DB -> Java。
 *
 * 数据流向
 * Java Article.tags(String[]) -> TypeHandler -> SQL 参数 tags_json(String)
 * DB tags_json(String) -> TypeHandler -> Java Article.tags(String[])
 */
public class StringArrayJsonTypeHandler extends BaseTypeHandler<String[]> {

    /**
     * 写库阶段调用（INSERT / UPDATE 参数绑定阶段）。
     *
     * 来源：Mapper 方法入参中的 String[]（例如 Article.tags）。
     * 去向：PreparedStatement 第 i 个占位符，最终进入数据库文本列（如 tags_json）。
     *
     * @param ps         JDBC 预编译语句对象
     * @param i          当前要写入的占位符位置（从 1 开始）
     * @param parameter  Java 侧的 String[] 值
     * @param jdbcType   JDBC 类型信息（本实现未显式使用）
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String[] parameter, JdbcType jdbcType) throws SQLException {
        // 把 String[] 转为 JSON 字符串后写入 SQL 参数，例如 ["spring","java"]
        ps.setString(i, toJson(parameter));
    }

    /**
     * 读库阶段调用（按列名取值时）。
     *
     * 来源：ResultSet 当前行的指定列字符串（如 tags_json）。
     * 去向：返回给 MyBatis，MyBatis 再设置到目标对象属性（如 Article.tags）。
     */
    @Override
    public String[] getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parseJsonArray(rs.getString(columnName));
    }

    /**
     * 读库阶段调用（按列下标取值时）。
     *
     * 来源：ResultSet 当前行的指定列字符串。
     * 去向：返回给 MyBatis，用于封装 Java 对象属性。
     */
    @Override
    public String[] getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parseJsonArray(rs.getString(columnIndex));
    }

    /**
     * 存储过程 / CallableStatement 场景下的读值方法。
     *
     * 来源：CallableStatement 的输出列字符串。
     * 去向：返回给 MyBatis，用于封装 Java 返回结果。
     */
    @Override
    public String[] getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parseJsonArray(cs.getString(columnIndex));
    }

    /**
     * 把数据库中的 JSON 文本解析为 String[]。
     *
     * 典型输入：["spring","mybatis"]
     * 典型输出：new String[]{"spring", "mybatis"}
     */
    private String[] parseJsonArray(String json) {
        // 数据库值为 null：按空数组处理，避免上层频繁判空
        if (json == null) {
            return new String[0];
        }

        // 去掉首尾空白，兼容数据库中存在额外空格的情况
        String text = json.trim();

        // 空字符串或 "[]" 都视为无标签
        if (text.isEmpty() || "[]".equals(text)) {
            return new String[0];
        }

        // 兜底兼容：不是标准 JSON 数组时，直接按单值数组返回，避免抛错中断查询
        if (!(text.startsWith("[") && text.endsWith("]"))) {
            return new String[]{text};
        }

        // 去掉最外层方括号，只处理数组内部内容
        String body = text.substring(1, text.length() - 1).trim();
        if (body.isEmpty()) {
            return new String[0];
        }

        // 按逗号拆分元素（当前实现满足本项目简单标签场景）
        String[] parts = body.split("\\s*,\\s*");
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            // 去掉元素外层双引号："java" -> java
            if (p.startsWith("\"") && p.endsWith("\"") && p.length() >= 2) {
                p = p.substring(1, p.length() - 1);
            }
            // 反转义：还原 \" 和 \\
            p = p.replace("\\\"", "\"").replace("\\\\", "\\");
            parts[i] = p;
        }
        return parts;
    }

    /**
     * 把 Java String[] 序列化为 JSON 字符串，用于写入数据库。
     *
     * 典型输入：new String[]{"spring", "mybatis"}
     * 典型输出：["spring","mybatis"]
     */
    private String toJson(String[] values) {
        // null 或空数组统一写为 []
        if (values == null || values.length == 0) {
            return "[]";
        }

        // 手动构造 JSON，减少额外依赖；同时处理特殊字符转义
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            // 标签值为空时按空字符串写入，避免 NullPointerException
            String v = values[i] == null ? "" : values[i];
            // JSON 转义：\ 和 " 必须转义
            v = v.replace("\\", "\\\\").replace("\"", "\\\"");
            sb.append("\"").append(v).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }
}
