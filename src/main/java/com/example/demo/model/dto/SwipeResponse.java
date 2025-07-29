package com.example.demo.model.dto;

/**
 * @file SwipeResponse.java
 * @brief 滑動操作回應資料傳輸物件
 * 
 * 用於封裝滑動操作的處理結果，包含是否配對成功、配對資訊和回應訊息。
 * 用於通知前端滑動操作的結果狀態。
 */
public class SwipeResponse {
    
    /**
     * @brief 是否配對成功的標記
     * 
     * true 表示雙方互相喜歡並配對成功，false 表示未配對成功。
     */
    private Boolean isMatched;
    
    /**
     * @brief 配對資訊
     * 
     * 當配對成功時，包含配對的詳細資訊。
     */
    private MatchResponse matchInfo;
    
    /**
     * @brief 回應訊息
     * 
     * 描述滑動操作結果的文字訊息。
     */
    private String message;
    
    /**
     * @brief 預設建構子
     */
    public SwipeResponse() {}
    
    /**
     * @brief 簡單回應建構子
     * @param isMatched 是否配對成功
     * @param message 回應訊息
     */
    public SwipeResponse(Boolean isMatched, String message) {
        this.isMatched = isMatched;
        this.message = message;
    }
    
    /**
     * @brief 完整回應建構子
     * @param isMatched 是否配對成功
     * @param matchInfo 配對資訊
     * @param message 回應訊息
     */
    public SwipeResponse(Boolean isMatched, MatchResponse matchInfo, String message) {
        this.isMatched = isMatched;
        this.matchInfo = matchInfo;
        this.message = message;
    }
    
    public Boolean getIsMatched() { return isMatched; }
    public void setIsMatched(Boolean isMatched) { this.isMatched = isMatched; }
    
    public MatchResponse getMatchInfo() { return matchInfo; }
    public void setMatchInfo(MatchResponse matchInfo) { this.matchInfo = matchInfo; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}