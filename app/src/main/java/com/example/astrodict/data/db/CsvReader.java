package com.example.astrodict.data.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Đọc file CSV (bảng dữ liệu dạng chữ, mở được bằng Excel) thành danh sách các dòng.
 * Quy ước của các file trong assets/data:
 * - Dòng đầu tiên là tên cột, mỗi dòng sau là một thiên thể.
 * - Các ô cách nhau bằng dấu phẩy. Ô có dấu phẩy hoặc dấu " thì đặt trong cặp "...",
 *   và mỗi dấu " bên trong được viết hai lần: "".
 * - Muốn xuống dòng trong một ô thì viết \n.
 */
final class CsvReader {

    private CsvReader() {
    }

    /** Mỗi dòng trả về là một Map "tên cột → giá trị". Ví dụ dong.get("ten") → "Sao Hỏa". */
    static List<Map<String, String>> doc(InputStream file) throws IOException {
        List<Map<String, String>> ketQua = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            String dongDau = reader.readLine();
            if (dongDau == null) {
                return ketQua;
            }
            // Excel có thể tự thêm ký tự ẩn BOM ở đầu file, cần bỏ đi để đọc đúng tên cột đầu tiên.
            List<String> tenCot = tachO(dongDau.replace("\uFEFF", ""));

            String dong;
            while ((dong = reader.readLine()) != null) {
                if (dong.trim().isEmpty()) {
                    continue;
                }
                List<String> cacO = tachO(dong);
                Map<String, String> ban = new HashMap<>();
                for (int i = 0; i < tenCot.size() && i < cacO.size(); i++) {
                    ban.put(tenCot.get(i), cacO.get(i).replace("\\n", "\n"));
                }
                ketQua.add(ban);
            }
        }
        return ketQua;
    }

    /** Tách một dòng thành các ô: a,"b, c",d → [a] [b, c] [d]. */
    static List<String> tachO(String dong) {
        List<String> cacO = new ArrayList<>();
        StringBuilder o = new StringBuilder();
        boolean trongNgoacKep = false;
        for (int i = 0; i < dong.length(); i++) {
            char c = dong.charAt(i);
            if (c == '"') {
                boolean haiDauLienNhau = i + 1 < dong.length() && dong.charAt(i + 1) == '"';
                if (trongNgoacKep && haiDauLienNhau) {
                    o.append('"'); // "" bên trong ô nghĩa là một dấu "
                    i++;
                } else {
                    trongNgoacKep = !trongNgoacKep;
                }
            } else if (c == ',' && !trongNgoacKep) {
                cacO.add(o.toString());
                o.setLength(0);
            } else {
                o.append(c);
            }
        }
        cacO.add(o.toString());
        return cacO;
    }
}
