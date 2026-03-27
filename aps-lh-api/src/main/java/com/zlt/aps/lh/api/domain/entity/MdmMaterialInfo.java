package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物料信息实体类
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@ApiModel(value = "物料信息对象", description = "物料信息对象")
@Data
@TableName(value = "T_MDM_MATERIAL_INFO")
public class MdmMaterialInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 工厂编号，字典：biz_factory_name
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.factoryCode", dictType = "biz_factory_name")
    @ApiModelProperty(value = "工厂编号，字典：biz_factory_name", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 工厂名称
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.factoryName")
    @ApiModelProperty(value = "工厂名称", name = "factoryName")
    @TableField(value = "FACTORY_NAME")
    private String factoryName;

    /**
     * 物料编号
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.materialCode")
    @ApiModelProperty(value = "物料编号", name = "materialCode")
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * MES物料编号
     */
    @ApiModelProperty(value = "MES物料编号", name = "mesMaterialCode")
    @TableField(value = "MES_MATERIAL_CODE")
    private String mesMaterialCode;

    /**
     * 物料描述
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.materialDesc")
    @ApiModelProperty(value = "物料描述", name = "materialDesc")
    @TableField(value = "MATERIAL_DESC")
    private String materialDesc;

    /**
     * 产品品类，字典：biz_product_type
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.productTypeCode", dictType = "biz_product_type")
    @ApiModelProperty(value = "产品品类，字典：biz_product_type", name = "productTypeCode")
    @TableField(value = "PRODUCT_TYPE_CODE")
    private String productTypeCode;

    /**
     * 产品品类名称
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.productTypeName")
    @ApiModelProperty(value = "产品品类名称", name = "productTypeName")
    @TableField(value = "PRODUCT_TYPE_NAME")
    private String productTypeName;

    /**
     * 品牌
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.brand", dictType = "biz_brand_type")
    @ApiModelProperty(value = "品牌", name = "brand")
    @TableField(value = "BRAND")
    private String brand;

    /**
     * 产品结构
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.structureName")
    @ApiModelProperty(value = "产品结构", name = "structureName")
    @TableField(value = "STRUCTURE_NAME")
    private String structureName;

    /**
     * 主花纹
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.mainPattern")
    @ApiModelProperty(value = "主花纹", name = "mainPattern")
    @TableField(value = "MAIN_PATTERN")
    private String mainPattern;

    /**
     * 规格
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.specifications")
    @ApiModelProperty(value = "规格", name = "specifications")
    @TableField(value = "SPECIFICATIONS")
    private String specifications;

    /**
     * 规格
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.specCode")
    @ApiModelProperty(value = "规格代号", name = "specCode")
    @TableField(value = "SPEC_CODE")
    private String specCode;

    /**
     * 花纹
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.pattern")
    @ApiModelProperty(value = "花纹", name = "pattern")
    @TableField(value = "PATTERN")
    private String pattern;

    /**
     * 寸口
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.proSize")
    @ApiModelProperty(value = "寸口", name = "proSize")
    @TableField(value = "PRO_SIZE")
    private String proSize;

    /**
     * 层级
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.layerCount")
    @ApiModelProperty(value = "层级", name = "layerCount")
    @TableField(value = "LAYER_COUNT")
    private String layerCount;

    /**
     * 单件重量 KG
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.unitWeight")
    @ApiModelProperty(value = "单件重量 KG", name = "unitWeight")
    @TableField(value = "UNIT_WEIGHT")
    private BigDecimal unitWeight;

    /**
     * 计量单位
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.unit")
    @ApiModelProperty(value = "计量单位", name = "unit")
    @TableField(value = "UNIT")
    private String unit;

    /**
     * 胎胚代码
     */
    @ApiModelProperty(value = "胎胚代码", name = "embryoCode")
    @TableField(value = "EMBRYO_CODE")
    private String embryoCode;

    /**
     * 成型法
     */
    @ApiModelProperty(value = "成型法", name = "mouldMethod")
    @TableField(value = "MOULD_METHOD")
    private String mouldMethod;

    /**
     * 状态，字典：sys_enable_disable
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.status", dictType = "sys_enable_disable")
    @ApiModelProperty(value = "状态，字典：sys_enable_disable", name = "status")
    @TableField(value = "STATUS")
    private String status;

    /**
     * 备注
     */
    @Excel(name = "ui.data.column.mdmMaterialInfo.remark")
    @ApiModelProperty(value = "备注", name = "remark")
    @TableField("REMARK")
    private String remark;

    /**
     * 销售编码
     */
    @ApiModelProperty(value = "销售编码", name = "salesCode")
    @TableField(value = "SALES_CODE")
    private String salesCode;

    /**
     * 产品分组
     */
    @ApiModelProperty(value = "产品分组", name = "productGroup")
    @TableField(value = "PRODUCT_GROUP")
    private String productGroup;

    /**
     * 产品编码
     */
    @ApiModelProperty(value = "产品编码", name = "productCode")
    @TableField(value = "PRODUCT_CODE")
    private String productCode;

    /**
     * 获取工厂+物料分组键
     */
    public String getGroupKey() {
        String keyFormat = "%s|*|%s";
        return String.format(keyFormat, getFactoryCode(), getMaterialCode());
    }
}
