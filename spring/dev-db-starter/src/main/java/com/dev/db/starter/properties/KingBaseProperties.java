//package com.dev.properties;
//
//import lombok.Getter;
//import lombok.Setter;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//
//import java.util.Map;
//
///**
// * Mysql属性
// *
// * @author zhuyouyi
// * @date 2022年07月18日
// */
//@Getter
//@Setter
//@ConfigurationProperties(prefix = KingBaseProperties.PREFIX)
//public class KingBaseProperties {
//
//    /**
//     * 前缀
//     */
//    public static final String PREFIX = "kingbase";
//
//    /**
//     * 数据源Map，key -> 数据源名称，value -> {@link Source}
//     */
//    private Map<String, Source> sources;
//
//    /**
//     * 数据源
//     */
//    @Getter
//    @Setter
//    public static class Source {
//
//        /**
//         * url
//         */
//        private String url;
//        /**
//         * 用户名
//         */
//        private String username;
//        /**
//         * 密码
//         */
//        private String password;
//        /**
//         * 最小空闲连接数
//         */
//        private int minIdle = 2;
//        /**
//         * 最大连接数
//         */
//        private int maxActive = 10;
//        /**
//         * 从连接池获取连接的最大等待时间，单位毫秒
//         */
//        private int maxWait = 60000;
//        /**
//         * 连接最大生存时间，单位毫秒
//         */
//        private int timeBetweenEvictionRunsMillis = 600000;
//        /**
//         * 空闲连接回收时间，单位毫秒
//         */
//        private int minEvictableIdleTimeMillis = 3600000;
//        /**
//         * driver class 名称
//         */
//        private String driverClassName = "com.kingbase8.Driver";
//        /**
//         * mapper xml Locations
//         */
//        private String mapperXmlLocations;
//        /**
//         * Mapper class 所在包
//         */
//        private String mapperClassPackages;
//    }
//}
