package com.shixian.common;

import java.util.List;

/**
 * 前后端共用的选项字典（后端的校验口径）。
 */
public final class MetaConstants {

    public static final List<String> TASTE_TAGS = List.of("清淡", "咸鲜", "酸甜", "香辣", "麻辣", "酱香");
    public static final List<String> INGREDIENT_CATEGORIES = List.of(
            "蔬菜", "水果", "肉禽", "水产", "蛋奶", "豆制品", "菌菇", "主食", "干货", "调味", "其它");
    public static final List<String> UNITS = List.of(
            "克", "毫升", "个", "根", "颗", "朵", "把", "节", "条", "块", "盒", "张", "袋");
    public static final List<String> RECIPE_CATEGORIES = List.of("家常菜", "素菜", "汤羹", "凉菜", "主食");
    public static final List<String> DIFFICULTIES = List.of("简单", "适中", "稍难");

    private MetaConstants() {
    }
}
