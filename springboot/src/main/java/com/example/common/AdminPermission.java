package com.example.common;

/**
 * 管理员权限配置
 * 定义各角色可访问的菜单和API
 */
public class AdminPermission {

    // 角色类型常量
    public static final String SUPER_ADMIN = "super_admin";      // 系统管理员
    public static final String SCENIC_ADMIN = "scenic_admin";    // 景点管理员
    public static final String CONTENT_REVIEWER = "content_reviewer"; // 内容审核员
    public static final String SCENIC_MODULE_ADMIN = "scenic_module_admin"; // 系统景点模块管理员
    public static final String GOODS_MODULE_ADMIN = "goods_module_admin";   // 系统商品模块管理员

    /**
     * 获取角色可访问的菜单路径
     */
    public static java.util.Map<String, java.util.List<String>> getRoleMenus() {
        java.util.Map<String, java.util.List<String>> map = new java.util.HashMap<>();

        // 系统管理员 - 全部权限
        map.put(SUPER_ADMIN, java.util.Arrays.asList(
            "/manager/home", "/manager/admin", "/manager/user",
            "/manager/theme", "/manager/scenic", "/manager/scenicLocation",
            "/manager/scenicCarousel", "/manager/scenicCollect",
            "/manager/ticketType", "/manager/ticket", "/manager/ticketCalendar", "/manager/ticketStatistics",
            "/manager/route", "/manager/checkIn",
            "/manager/category", "/manager/goods", "/manager/goodsCarousel", "/manager/goodsCollect",
            "/manager/article", "/manager/articleCarousel",
            "/manager/scenicComment", "/manager/goodsComment", "/manager/articleComment",
            "/manager/orders", "/manager/statistics", "/manager/recharge",
            "/manager/person", "/manager/password"
        ));

        // 景点管理员 - 只能管理自己景点的内容（无轮播图/收藏管理权限）
        map.put(SCENIC_ADMIN, java.util.Arrays.asList(
            "/manager/home",
            "/manager/scenic", "/manager/scenicLocation",
            "/manager/ticket", "/manager/ticketCalendar", "/manager/ticketStatistics",
            "/manager/goods",
            "/manager/orders",
            "/manager/person", "/manager/password"
        ));

        // 系统景点模块管理员 - 管理全部景点和景点管理员
        map.put(SCENIC_MODULE_ADMIN, java.util.Arrays.asList(
            "/manager/home", "/manager/admin",
            "/manager/theme", "/manager/scenic", "/manager/scenicLocation",
            "/manager/scenicCarousel", "/manager/scenicCollect",
            "/manager/ticketType", "/manager/ticket", "/manager/ticketCalendar", "/manager/ticketStatistics",
            "/manager/person", "/manager/password"
        ));

        // 系统商品模块管理员 - 管理全部商品和订单
        map.put(GOODS_MODULE_ADMIN, java.util.Arrays.asList(
            "/manager/home",
            "/manager/category", "/manager/goods", "/manager/goodsCarousel", "/manager/goodsCollect",
            "/manager/orders", "/manager/statistics",
            "/manager/person", "/manager/password"
        ));

        // 内容审核员 - 文章和评论审核
        map.put(CONTENT_REVIEWER, java.util.Arrays.asList(
            "/manager/home",
            "/manager/article", "/manager/articleCarousel",
            "/manager/scenicComment", "/manager/goodsComment", "/manager/articleComment",
            "/manager/person", "/manager/password"
        ));

        return map;
    }

    /**
     * 检查角色是否有权限访问指定路径
     */
    public static boolean hasPermission(String roleType, String path) {
        java.util.List<String> menus = getRoleMenus().get(roleType);
        if (menus == null) return false;
        for (String menu : menus) {
            if (path.equals(menu) || path.startsWith(menu + "/")) {
                return true;
            }
        }
        return false;
    }
}
