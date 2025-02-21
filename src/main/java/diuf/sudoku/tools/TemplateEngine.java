package diuf.sudoku.tools;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TemplateEngine {

    static String LOAD_ERROR ="";
    // 模板引擎的核心方法：接受模板和数据映射，返回替换后的字符串
    public static String render(String template, Map<String, Object> data) {
        // 正则匹配模板中的占位符 (如 {{name}})
        Pattern pattern = Pattern.compile("\\{\\{(\\w+)\\}\\}");
        Matcher matcher = pattern.matcher(template);

        // 使用StringBuffer来存储结果
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            // 获取占位符的名称 (去掉 {{ 和 }}，只取中间部分)
            String key = matcher.group(1);
            // 查找数据映射中的值
            Object value = data.get(key);
            // 如果数据存在，替换占位符，否则保持占位符不变
            if (value != null) {
                matcher.appendReplacement(result, escapeHtml(value.toString()));
            } else {
                matcher.appendReplacement(result, "{{" + key + "}}");  // 如果没有对应的值，保持原占位符
            }
        }

        // 最后替换掉所有匹配的占位符
        matcher.appendTail(result);

        return result.toString();
    }

    // 防止 XSS 攻击的 HTML 转义处理 (可选)
    private static String escapeHtml(String input) {
        if (input == null) {
            return null;
        }
        // 替换 HTML 中特殊字符（如 <, >, &, " 等）
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    public static String loadTemplate(Object caller, String fileName) {
        Class<?> callerClass = caller.getClass();
        // Package as path
        String[] parts = callerClass.getName().split("\\.");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length - 2; i++) {
            sb.append(parts[i]);
            sb.append('/');
        }
        sb.append(parts[parts.length - 2]);
        String pkg = sb.toString();

        InputStream input = callerClass.getResourceAsStream("/" + pkg + "/" + fileName);
        if (input == null) {
            System.err.println("Resource not found: " + fileName);
            return LOAD_ERROR.replace("{0}", fileName);
        }
        try {
            Reader reader0 = new InputStreamReader(input, "UTF-8");
            Reader reader = new BufferedReader(reader0);
            char[] buffer = new char[4096];
            StringBuilder builder = new StringBuilder();
            int read = reader.read(buffer);
            while (read > 0) {
                builder.append(buffer, 0, read);
                read = reader.read(buffer);
            }
            reader.close();
            return  builder.toString();
        } catch (IOException ex) {
            ex.printStackTrace();
            return LOAD_ERROR.replace("{0}", fileName);
        }
    }

    // 测试用例
    public static void main(String[] args) {
        String template = "<h1>Hello, {{name}}!</h1>" +
                "<p>You have <b>{{count}}</b> new messages.</p>" +
                "<a href=\"{{url}}\">Click here</a> to read more.";

        // 数据映射
        Map<String, Object> data = new HashMap<>();
        data.put("name", "Alice");
        data.put("count", 5);
        data.put("url", "http://example.com");

        // 渲染模板
        String result = render(template, data);

        System.out.println(result);
    }
}
