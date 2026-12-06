package dev.chasm.chasm.client;

/**
 * 进度界面分页的共享状态：原版/各模组的进度选项卡数量经常超过屏幕宽度，
 * NeoForge 21.1.252 尚无官方分页，这里用共享静态状态让两个 mixin 协作翻页。
 */
public final class AdvancementsPager {

    /** 每页最多选项卡数 = 原版四侧槽位上限之和（ABOVE 6 + BELOW 6 + LEFT 4 + RIGHT 4） */
    public static final int MAX_TABS = 20;

    /** 当前页（0 起） */
    public static int page = 0;

    /** 是否启用分页（选项卡数量超过一页时才启用） */
    public static boolean active = false;

    /** 页数 - 1 */
    public static int maxPages = 0;

    private AdvancementsPager() {
    }
}
