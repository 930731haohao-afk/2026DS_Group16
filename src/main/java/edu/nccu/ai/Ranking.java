/*
 * 【檔案摘要】計算單一網頁的分數
 * 1. pageScore：網頁和關鍵字有多相關。
 * 2. intentScore：網頁是否符合使用者的搜尋目的。
 * 這個檔案一次只看一頁；整個網站的總分與排序由 SearchEngine.java 負責。
 */
package edu.nccu.ai;

import edu.nccu.ai.Models.Page;
import java.util.*;

/** Inspectable scoring rules, intentionally kept separate from external model scores. */
public final class Ranking {
    private Ranking() { }
    // 【做什麼】單頁分數 = 每個命中詞的 (1 + ln(次數)) 加總 / sqrt(1 + 文字長度 / 1200)。
    // 【目的】衡量相關程度，同時降低重複堆字與長文章的優勢。
    public static double pageScore(Map<String,Integer> counts, int textLength) {
        // 只計算有出現的詞；取對數後，次數越多，增加的分數越少。
        double score = counts.values().stream().filter(n -> n > 0).mapToDouble(n -> 1 + Math.log(n)).sum();
        // 除以長度調整值，避免文章只因為字多就得高分。
        return round(score / Math.sqrt(1 + Math.max(0, textLength) / 1200.0));
    }
    // 【做什麼】依搜尋目的檢查訊號詞，每種詞加 0.5 分，每頁最多 3 分。
    // 【目的】讓主題相同的網頁中，較符合搜尋目的的得到較高分。
    public static double intentScore(Page page, String intent) {
        // 依搜尋目的選擇訊號詞：build 應用、compare 比較，其餘為 concept 概念。
        List<String> signals = switch (intent) {
            case "build" -> List.of("程式", "步驟", "安裝", "實作", "應用", "案例", "實證", "政策建議",
                "code", "pip", "python", "implementation", "application", "case study", "empirical", "policy recommendations");
            case "compare" -> List.of("比較", "差異", "取捨", "適用", "爭議", "論點", "利弊",
                "comparison", "versus", "trade-off", "difference", "debate", "arguments");
            default -> List.of("概念", "原理", "定義", "入門", "背景", "概述",
                "definition", "intuition", "overview", "beginner", "introduction", "background");
        };
        String full = page.title() + " " + page.text();
        // 計算出現了幾「種」訊號詞，同一個詞重複出現只算一次。
        long hits = signals.stream().filter(t -> KeywordCounter.count(full, t) > 0).count();
        // 訊號詞出現在標題時額外加分，標題加分最多 1 分。
        long titleHits = signals.stream().filter(t -> KeywordCounter.count(page.title(), t) > 0).count();
        return Math.min(3.0, hits * 0.5 + Math.min(1.0, titleHits * 0.5));
    }
    // 【做什麼】擷取第一個關鍵字附近的文字，最多 360 字。
    // 【目的】顯示搜尋結果摘要，不影響分數。
    public static String snippet(String text, List<String> keywords) {
        String clean = text.replaceAll("\\s+", " ").strip();
        if (clean.length() <= 360) return clean;
        String lower = clean.toLowerCase(Locale.ROOT);
        int first = Integer.MAX_VALUE;
        for (String keyword : keywords) {
            int at = lower.indexOf(keyword.toLowerCase(Locale.ROOT));
            if (at >= 0) first = Math.min(first, at);
        }
        int start = first == Integer.MAX_VALUE ? 0 : Math.max(0, first - 70);
        int end = Math.min(clean.length(), start + 360);
        return (start == 0 ? "" : "…") + clean.substring(start, end) + (end == clean.length() ? "" : "…");
    }
    // 【做什麼】四捨五入到小數第三位。
    // 【目的】統一分數的格式。
    public static double round(double value) { return Math.round(value * 1000.0) / 1000.0; }
}
