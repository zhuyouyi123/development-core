package com.dev.common.utils;

import java.util.*;

public class RandomPhoneGenerator {

    // 常见手机号前缀（3位）
    private static final String[] PHONE_PREFIXES = {
        "130", "131", "132", "133", "134", "135", "136", "137", "138", "139",
        "145", "147", "149",
        "150", "151", "152", "153", "155", "156", "157", "158", "159",
        "166",
        "170", "171", "173", "175", "176", "177", "178",
        "180", "181", "182", "183", "184", "185", "186", "187", "188", "189",
        "191", "198", "199"
    };

    public static void main(String[] args) {
        Set<String> phones = generateUniquePhones(10000);
        System.out.println("生成了 " + phones.size() + " 个不重复手机号");

        // 可选：输出前10个
        phones.stream().limit(10).forEach(System.out::println);
    }

    /**
     * 生成指定数量的不重复手机号
     */
    public static Set<String> generateUniquePhones(int count) {
        Set<String> phoneSet = new HashSet<>();
        Random random = new Random();

        while (phoneSet.size() < count) {
            // 随机选择一个前缀
            String prefix = PHONE_PREFIXES[random.nextInt(PHONE_PREFIXES.length)];
            // 生成8位随机数字（不足8位前面补0）
            StringBuilder suffix = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                suffix.append(random.nextInt(10));
            }
            String phone = prefix + suffix.toString();
            phoneSet.add(phone); // Set 自动去重
        }

        return phoneSet;
    }
}