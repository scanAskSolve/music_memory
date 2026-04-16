package com.musicmemory.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * YouTube 音樂解析請求
 */
@Data
public class MusicParseDTO {

    @NotBlank(message = "YouTube 網址不可為空")
    private String url;
}
