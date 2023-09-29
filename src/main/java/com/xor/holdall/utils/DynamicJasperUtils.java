package com.xor.holdall.utils;

import ar.com.fdvs.dj.domain.Style;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Border;
import ar.com.fdvs.dj.domain.constants.Font;
import ar.com.fdvs.dj.domain.constants.HorizontalAlign;
import ar.com.fdvs.dj.domain.constants.VerticalAlign;

import java.awt.*;

public abstract class DynamicJasperUtils {

    public static final Color headerColorPrimary = new Color(1, 100, 232);
    public static final Color headerTextPrimary = new Color(255, 255, 255);

    public static final StyleBuilder COLUMN_STYLE_CENTER_ALIGNED = new StyleBuilder(true).setHorizontalAlign(HorizontalAlign.CENTER).setFont(Font.ARIAL_SMALL);
    public static final StyleBuilder COLUMN_STYLE_RIGHT_ALIGNED = new StyleBuilder(true).setHorizontalAlign(HorizontalAlign.RIGHT).setPaddingRight(5).setFont(Font.ARIAL_SMALL);
    public static final StyleBuilder COLUMN_STYLE_LEFT_ALIGNED = new StyleBuilder(true).setHorizontalAlign(HorizontalAlign.LEFT).setPaddingLeft(5).setFont(Font.ARIAL_SMALL);

    public static final StyleBuilder COLUMN_HEADER_STYLE_RIGHT_ALIGNED = new StyleBuilder(true).setVerticalAlign(VerticalAlign.MIDDLE)
            .setHorizontalAlign(HorizontalAlign.CENTER).setBackgroundColor(DynamicJasperUtils.headerColorPrimary).setTextColor(DynamicJasperUtils.headerTextPrimary)
            .setFont(Font.ARIAL_MEDIUM_BOLD).setPaddingRight(5).setTransparent(false).setBorderBottom(Border.THIN());

    public static final StyleBuilder COLUMN_HEADER_STYLE_LEFT_ALIGNED = new StyleBuilder(true).setVerticalAlign(VerticalAlign.MIDDLE)
            .setHorizontalAlign(HorizontalAlign.CENTER).setBackgroundColor(DynamicJasperUtils.headerColorPrimary).setTextColor(DynamicJasperUtils.headerTextPrimary)
            .setFont(Font.ARIAL_MEDIUM_BOLD).setPaddingLeft(5).setTransparent(false).setBorderBottom(Border.THIN());

    public static final StyleBuilder COLUMN_HEADER_STYLE_CENTER_ALIGNED = new StyleBuilder(true).setVerticalAlign(VerticalAlign.MIDDLE)
            .setHorizontalAlign(HorizontalAlign.CENTER).setBackgroundColor(DynamicJasperUtils.headerColorPrimary).setTextColor(DynamicJasperUtils.headerTextPrimary)
            .setFont(Font.ARIAL_MEDIUM_BOLD).setTransparent(false).setBorderBottom(Border.THIN());

    public static final Style GLOBAL_HEADER_STYLE = new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).build();
    public static final Style GLOBAL_HEADER_STYLE_PT_5_PB_10 = new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setPaddingTop(0).setPaddingBottom(10).build();

}
