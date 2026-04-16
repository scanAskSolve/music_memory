package com.musicmemory.model.dto;

import com.musicmemory.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 音樂清單查詢請求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MusicQueryDTO extends PageQuery {

    private String keyword;

    private String filter;
}
