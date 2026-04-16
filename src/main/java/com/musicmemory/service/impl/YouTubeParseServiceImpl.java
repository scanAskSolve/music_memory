package com.musicmemory.service.impl;

import com.musicmemory.common.ResultCode;
import com.musicmemory.common.exception.BizException;
import com.musicmemory.constant.MusicMemoryConstants;
import com.musicmemory.model.vo.MusicParseVO;
import com.musicmemory.service.YouTubeParseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * YouTube 解析服務實作。
 * 使用 YouTube oEmbed API 取得基本元資料，生產環境可替換為 YouTube Data API v3。
 */
@Slf4j
@Service
public class YouTubeParseServiceImpl implements YouTubeParseService {

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile(
            "(?:youtube\\.com/watch\\?v=|youtu\\.be/)([\\w-]{11})"
    );

    private static final String OEMBED_URL = "https://www.youtube.com/oembed?url=%s&format=json";

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public MusicParseVO parse(String url) {
        if (!url.matches(MusicMemoryConstants.YOUTUBE_URL_REGEX)) {
            throw new BizException(ResultCode.UNSUPPORTED_URL);
        }

        String videoId = extractVideoId(url);
        log.info("解析 YouTube 影片, videoId={}", videoId);

        try {
            String oembedUrl = String.format(OEMBED_URL, url);
            var response = restTemplate.getForObject(oembedUrl, java.util.Map.class);

            MusicParseVO vo = new MusicParseVO();
            if (response != null) {
                vo.setTitle((String) response.get("title"));
                vo.setArtist((String) response.get("author_name"));
                vo.setChannelName((String) response.get("author_name"));
                vo.setThumbnail((String) response.get("thumbnail_url"));
            }
            vo.setOriginalUrl(url);
            vo.setIsCover(false);
            vo.setDuration(0);

            return vo;
        } catch (Exception e) {
            log.error("YouTube 解析失敗, url={}", url, e);
            throw new BizException(ResultCode.YOUTUBE_PARSE_FAILED, e);
        }
    }

    private String extractVideoId(String url) {
        Matcher matcher = VIDEO_ID_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new BizException(ResultCode.UNSUPPORTED_URL, "無法提取影片 ID");
    }
}
