/*
 * 【檔案摘要】定義各檔案共用的資料格式
 * record 可以想成固定欄位的表格，只存放資料，沒有計算邏輯。
 */
package edu.nccu.ai;

import java.util.List;
import java.util.Map;

/** Shared immutable data exchanged by the crawler, ranking engine and providers. */
public final class Models {
    private Models() { }
    // 一個網頁：網址、標題、內文與連結。抓取後交給計分使用。
    public record Page(String url, String title, String text, List<String> links,
                       String source, boolean synthetic) { }
    // 搜尋來源回傳的一筆資料：網址、標題與摘要。
    public record WebHit(String url, String title, String snippet, String provider) { }
    // 使用者的搜尋設定：查詢、目的、深度、頁數、結果數與是否擴展。
    public record SearchOptions(String query, String intent, int maxDepth, int maxPages,
                                int limit, boolean expand) { }
    // 網址樹的一個節點：深度、關鍵字次數、單頁分數與子節點。
    public record TreeNode(String url, String title, int depth, Map<String,Integer> counts,
                           double pageScore, List<TreeNode> children, String status, String warning) { }
    // 一筆搜尋結果：包含規則分數、需求分數與排序用的最終分數。
    public record SearchResult(String url, String title, String snippet, String source,
                               int originalRank, Map<String,Integer> counts, double ruleScore,
                               double intentScore, double finalScore, Double jevScore, TreeNode tree) { }
    // 整次搜尋的報告：所有結果、關鍵字、警告與抓取頁數。
    public record SearchReport(String query, String intent, List<String> keywords,
                               List<String> expandedKeywords, List<SearchResult> results,
                               List<String> warnings, int pagesFetched, boolean truncated) { }
    // 取得候選網址的介面，讓不同搜尋來源可以互換。
    @FunctionalInterface public interface SearchBackend {
        List<String> candidates(String query, int limit) throws Exception;
    }
    // 讀取網頁內容的介面，讓真實網頁與示範資料可以互換。
    @FunctionalInterface public interface PageSource {
        Page fetch(String url) throws Exception;
    }
}
