package com.ruoyi.common.core.annotation;

import java.lang.annotation.*;

/**
 * Excel注解定义
 * 用于标记需要导出的字段
 *
 * @author 自动生成
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Excel {

    /**
     * 导出到Excel中的名字
     */
    String name() default "";

    /**
     * 日期格式
     */
    String dateFormat() default "";

    /**
     * 读取内容转表达式
     */
    String readConverterExp() default "";

    /**
     * 分隔符，读取字符串属性内容打包为数组
     */
    String separator() default ",";

    /**
     * 列宽
     */
    int width() default 16;

    /**
     * 列排序
     */
    int sort() default 0;

    /**
     * 提示信息
     */
    String prompt() default "";

    /**
     * 设置只能选择不能输入的列内容
     */
    String[] combo() default {};

    /**
     * 是否导出数据
     */
    boolean isExport() default true;

    /**
     * 另一个类中的属性名称,支持多级获取,以小数点隔开
     */
    String targetAttr() default "";

    /**
     * 字段类型
     */
    ColumnType cellType() default ColumnType.STRING;

    /**
     * 导出类型（0数字 1字符串）
     */
    ColumnType exportType() default ColumnType.STRING;

    /**
     * 导出时在excel中每个列的高度 单位为字符
     */
    double height() default 12;

    /**
     * 字段所属组
     */
    String[] group() default {};

    /**
     * 字段所属分组
     */
    String[] groups() default {};

    /**
     * 字典类型
     */
    String dictType() default "";

    /**
     * 列类型
     */
    enum ColumnType {
        NUMERIC,
        STRING,
        IMAGE
    }
}
