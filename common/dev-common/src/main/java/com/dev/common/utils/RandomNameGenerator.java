package com.dev.common.utils;

import java.util.*;

public class RandomNameGenerator {

    // 常见单姓（部分）
    private static final String[] SURNAMES = {
        "王", "李", "张", "刘", "陈", "杨", "赵", "黄", "周", "吴",
        "徐", "孙", "胡", "朱", "高", "林", "何", "郭", "马", "罗",
        "梁", "宋", "郑", "谢", "韩", "唐", "冯", "于", "董", "萧"
    };

    // 常见复姓（可选）
    private static final String[] COMPOUND_SURNAMES = {
        "欧阳", "上官", "皇甫", "司徒", "诸葛", "夏侯", "尉迟", "公孙"
    };

    // 高频名字用字（男女通用）
    private static final String NAME_CHARS =
        "伟杰芳明丽强华建军磊洋艳勇军峰超波涛鹏飞燕红梅" +
        "静敏霞平刚辉玲丹宁慧娟秀英华琴琳颖雪倩婷浩宇轩" +
        "梓涵子墨一诺欣怡诗涵宇辰若溪睿泽语桐沐阳依诺";

    public static void main(String[] args) {
        Set<String> names = generateUniqueNames(10000);
        System.out.println("生成了 " + names.size() + " 个不重复姓名");
        
        // 可选：写入文件
        // writeToFile(names, "names.txt");
    }

    public static Set<String> generateUniqueNames(int count) {
        Set<String> nameSet = new HashSet<>();
        Random random = new Random();

        while (nameSet.size() < count) {
            String surname;

            // 90% 概率为单姓，10% 为复姓
            if (random.nextInt(10) == 0) {
                surname = COMPOUND_SURNAMES[random.nextInt(COMPOUND_SURNAMES.length)];
            } else {
                surname = SURNAMES[random.nextInt(SURNAMES.length)];
            }

            // 名字长度：1 或 2 个字（总姓名长度 2~4 字）
            int givenNameLength = random.nextBoolean() ? 1 : 2;
            StringBuilder givenName = new StringBuilder();
            for (int i = 0; i < givenNameLength; i++) {
                char c = NAME_CHARS.charAt(random.nextInt(NAME_CHARS.length()));
                givenName.append(c);
            }

            String fullName = surname + givenName.toString();
            nameSet.add(fullName); // Set 自动去重
        }

        return nameSet;
    }

    // 可选：写入文件
    public static void writeToFile(Set<String> names, String filename) {
        try (var writer = new java.io.FileWriter(filename)) {
            for (String name : names) {
                writer.write(name + System.lineSeparator());
            }
            System.out.println("已写入文件: " + filename);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}