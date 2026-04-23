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

import java.util.Map;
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

    /**
     * 從 YouTube 標題中提取演出者名稱的常見模式：
     * <ul>
     *   <li>演出者《歌名》... — 中文書名號</li>
     *   <li>演出者「歌名」... — 日式引號</li>
     *   <li>演出者『歌名』... — 日式雙引號</li>
     *   <li>演出者 - 歌名</li>
     *   <li>演出者 — 歌名 (em dash)</li>
     *   <li>演出者 ─ 歌名 (horizontal bar)</li>
     *   <li>演出者 | 歌名</li>
     * </ul>
     */
    private static final Pattern ARTIST_TITLE_PATTERN = Pattern.compile(
            "^(.+?)[\\s]*(?:《|「|『|\\s[-–—─|]\\s)"
    );

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public MusicParseVO parse(String url) {
        log.info("[YouTube 解析] 開始解析, url={}", url);

        if (!url.matches(MusicMemoryConstants.YOUTUBE_URL_REGEX)) {
            log.warn("[YouTube 解析] 不支援的網址格式, url={}", url);
            throw new BizException(ResultCode.UNSUPPORTED_URL);
        }

        String videoId = extractVideoId(url);
        log.info("[YouTube 解析] 提取 videoId={}", videoId);

        try {
            String oembedUrl = String.format(OEMBED_URL, url);
            log.debug("[YouTube 解析] 呼叫 oEmbed API: {}", oembedUrl);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(oembedUrl, Map.class);

            log.info("[YouTube 解析] oEmbed 回傳: {}", response);

            MusicParseVO vo = new MusicParseVO();
            if (response != null) {
                String title = (String) response.get("title");
                String channelName = (String) response.get("author_name");

                vo.setTitle(title);
                vo.setChannelName(channelName);
                vo.setCoverUrl((String) response.get("thumbnail_url"));

                // 嘗試從標題中提取演出者，否則使用頻道名稱
                String artist = extractArtistFromTitle(title);
                vo.setArtist(artist != null ? artist : channelName);
                log.info("[YouTube 解析] 演出者提取: titleArtist={}, channelName={}, 最終artist={}",
                        artist, channelName, vo.getArtist());
            } else {
                log.warn("[YouTube 解析] oEmbed 回傳為 null, videoId={}", videoId);
            }
            vo.setYoutubeUrl(url);
            vo.setIsCover(false);
            vo.setDurationSeconds(0);

            log.info("[YouTube 解析] 解析完成, title={}, artist={}, coverUrl={}, youtubeUrl={}",
                    vo.getTitle(), vo.getArtist(), vo.getCoverUrl(), vo.getYoutubeUrl());

            return vo;
        } catch (Exception e) {
            log.error("[YouTube 解析] 解析失敗, url={}, videoId={}, error={}", url, videoId, e.getMessage(), e);
            throw new BizException(ResultCode.YOUTUBE_PARSE_FAILED, e);
        }
    }

    /**
     * 從 YouTube 影片標題中提取演出者名稱。
     * <p>
     * 常見格式範例：
     * <ul>
     *   <li>"王識賢&amp;孫淑媚《雲中月圓》官方MV" → "王識賢&amp;孫淑媚"</li>
     *   <li>"周杰倫 - 晴天 Official MV" → "周杰倫"</li>
     *   <li>"YOASOBI「アイドル」Official Music Video" → "YOASOBI"</li>
     *   <li>"五月天 — 知足 MV" → "五月天"</li>
     * </ul>
     *
     * @param title YouTube 影片標題
     * @return 提取到的演出者名稱，若無法辨識則回傳 null
     */
    private String extractArtistFromTitle(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        Matcher matcher = ARTIST_TITLE_PATTERN.matcher(title);
        if (matcher.find()) {
            String artist = matcher.group(1).trim();
            // 避免提取到過長的文字（可能整段都是標題而非演出者）
            if (!artist.isEmpty() && artist.length() <= 50) {
                return artist;
            }
        }
        return null;
    }

    private String extractVideoId(String url) {
        Matcher matcher = VIDEO_ID_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        log.warn("[YouTube 解析] 無法提取影片 ID, url={}", url);
        throw new BizException(ResultCode.UNSUPPORTED_URL, "無法提取影片 ID");
    }
}
