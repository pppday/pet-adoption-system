package com.zhaolan202401150336.config;

import org.springframework.core.convert.converter.Converter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 自定义日期类型转换器：将表单或 URL 参数中的日期字符串转换为 java.util.Date
 *
 * @author 赵岚 (202401150336)
 */
public class DateConverter implements Converter<String, Date> {

    private static final String[] PATTERNS = {"yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy/MM/dd"};

    @Override
    public Date convert(String source) {
        if (source == null || source.trim().isEmpty()) {
            return null;
        }
        String text = source.trim();
        for (String pattern : PATTERNS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern);
                sdf.setLenient(false);
                return sdf.parse(text);
            } catch (ParseException ignored) {
                // 尝试下一种格式
            }
        }
        throw new IllegalArgumentException("无法解析日期格式: " + source + "，请使用 yyyy-MM-dd");
    }
}
