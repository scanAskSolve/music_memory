package com.musicmemory.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 通用分頁查詢參數
 */
@Data
public class PageQuery {

    @Min(value = 1, message = "頁碼最小為 1")
    private int page = 1;

    @Min(value = 1, message = "每頁最少 1 筆")
    @Max(value = 100, message = "每頁最多 100 筆")
    private int size = 20;

    private String sort;

    private String order = "desc";
}
