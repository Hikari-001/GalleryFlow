package com.galleryflow.ui.settings

import android.content.Context
import androidx.compose.runtime.*

/**
 * Lightweight runtime string localization.
 * Reads the current language from [SettingsManager] and resolves keys.
 */
object AppStrings {

    private val table = mapOf(
            // ── Settings ──
            "settings_title" to listOf("设置", "Settings", "設定"),
            "language_label" to listOf("语言", "Language", "言語"),
            "chinese" to listOf("中文", "Chinese", "中国語"),
            "english" to listOf("English", "English", "英語"),
            "japanese" to listOf("日本語", "Japanese", "日本語"),
            "theme_color" to listOf("主题色彩", "Theme Color", "テーマカラー"),
            "deep_sea" to listOf("深海", "Deep Sea", "深海"),
            "warm_wood" to listOf("暖木", "Warm Wood", "暖木"),
            "forest" to listOf("森林", "Forest", "森林"),
            "ivory" to listOf("象牙白", "Ivory", "アイボリー"),
            "system" to listOf("系统", "System", "システム"),
            "custom" to listOf("自选", "Custom", "カスタム"),
            "auto_scroll" to listOf("自动滚动", "Exhibition Auto Scroll", "自動スクロール"),
            "overview_flow" to listOf("概览轮播", "Overview Flow", "概要フロー"),
            "inside_exhibition" to listOf("展览内部", "Inside Exhibition", "展示内部"),
            "interval" to listOf("间隔", "Interval", "間隔"),
            "font_system" to listOf("字体系统", "Font System", "フォント"),
            "api_key_label" to listOf("AI 接口", "AI API", "AI API"),
            "api_key_hint" to listOf("配置 AI 接口密钥以启用智能策展。", "Configure your AI API key for smart curation.", "AIキュレーション用のAPIキーを設定。"),
            "api_key_field" to listOf("API Key", "API Key", "APIキー"),
            "base_url" to listOf("基础 URL", "Base URL", "ベースURL"),
            "save_api" to listOf("保存 API 设置", "Save API Settings", "API設定を保存"),
            "api_saved" to listOf("API 配置已保存。", "API configuration saved.", "API設定を保存しました。"),
            "about_label" to listOf("关于", "About", "について"),
            "background" to listOf("背景色", "Background", "背景"),
            "surface_card" to listOf("表面 / 卡片", "Surface / Card", "表面/カード"),
            "accent" to listOf("强调色", "Accent", "アクセント"),
            "text_primary" to listOf("主文字色", "Text Primary", "メインテキスト"),
            "text_secondary" to listOf("次文字色", "Text Secondary", "サブテキスト"),
            "preview_label" to listOf("预览", "PREVIEW", "プレビュー"),
            "exhibition_title" to listOf("展览标题", "Exhibition Title", "展示タイトル"),
            "preview_narrative" to listOf("一段电影般的叙述跨越这些画面展开。每张影像讲述着更大故事的一个片段。",
                "A cinematic narrative unfolds across these frames. Each image tells a fragment of the larger story.",
                "映画のような物語がこれらのフレームに広がる。各イメージはより大きな物語の一片を語る。"),
            "theme_tag" to listOf("主题", "theme", "テーマ"),
            "photos_tag" to listOf("12 张照片", "12 photos", "12枚の写真"),
            "runtime_key_set" to listOf("✓ 运行时密钥已设置", "✓ Runtime key set", "✓ ランタイムキー設定済み"),
            // ── Flow Screen ──
            "gallery_flow" to listOf("Gallery Flow", "GALLERY FLOW", "GALLERY FLOW"),
            "loading" to listOf("加载中…", "Loading…", "読み込み中…"),
            "go_to_library" to listOf("前往图库创建你的第一个展览", "Go to Library to create your first exhibition", "ライブラリで最初の展示を作成"),
            "delete_exhibition" to listOf("删除展览", "Delete Exhibition", "展示を削除"),
            "delete_confirm" to listOf("将被永久删除。", "will be permanently removed.", "は永久に削除されます。"),
            "delete_btn" to listOf("删除", "Delete", "削除"),
            "cancel" to listOf("取消", "Cancel", "キャンセル"),
            "photos_unit" to listOf("张照片", "photos", "枚"),
            // ── Exhibition ──
            "tap_to_reveal" to listOf("点击显示", "Tap to reveal", "タップで表示"),
            // ── Library ──
            "library_title" to listOf("图库", "Library", "ライブラリ"),
            // ── Main / Permissions ──
            "grant_access" to listOf("授予权限", "Grant Access", "アクセス許可"),
            "app_subtitle" to listOf("影像流", "影像流", "影像流"),
            "perm_desc" to listOf("你的照片，重新构想为电影级3D展览。", "Your photos, reimagined as cinematic 3D exhibitions.", "あなたの写真を映画のような3D展示に。"),
            "perm_need" to listOf("Gallery Flow 需要访问你的照片和音乐。", "To begin, Gallery Flow needs access to your photos and music.", "Gallery Flowは写真と音楽へのアクセスが必要です。"),
            // ── Bottom nav ──
            "nav_flow" to listOf("Flow", "Flow", "フロー"),
            "nav_library" to listOf("图库", "Library", "ライブラリ"),
            // ── Create Exhibition ──
            "create_exhibition_title" to listOf("创建展览", "Create Exhibition", "展示を作成"),
            "new_exhibition" to listOf("新建展览", "New Exhibition", "新しい展示"),
            "selected_photos" to listOf("已选照片", "Selected Photos", "選択した写真"),
            "title_field" to listOf("标题", "Title", "タイトル"),
            "narrative_field" to listOf("叙述", "Narrative", "ナラティブ"),
            "theme_field" to listOf("主题", "Theme", "テーマ"),
            // ── Library ──
            "selected_count" to listOf("已选 %d 张", "%d selected", "%d枚選択"),
            "no_photos" to listOf("未找到照片", "No photos found", "写真が見つかりません"),
            "long_press_hint" to listOf("长按选择照片", "Long press to select photos", "長押しで写真を選択"),
            // ── Exhibition viewer ──
            "autoplay_auto" to listOf("自动", "AUTO", "自動"),
            "autoplay_manual" to listOf("手动", "MANUAL", "手動"),
            "photo_counter" to listOf("%d / %d", "%d / %d", "%d / %d"),
            // ── Delete dialog ──
            "delete_warning" to listOf("「%s」将被永久删除。", "\"%s\" will be permanently removed.", "「%s」は永久に削除されます。"),
            // ── Gallery 3D controls ──
            "tab_crop" to listOf("裁剪", "Crop", "クロップ"),
            "tab_color" to listOf("色彩", "Color", "カラー"),
            "tab_music" to listOf("音乐", "Music", "音楽"),
            "zoom_label" to listOf("缩放", "Zoom", "ズーム"),
            "zoom_hint" to listOf("在照片上双指缩放 & 拖动", "Pinch on photo to zoom & pan freely", "写真をピンチでズーム＆パン"),
            "reset_btn" to listOf("重置", "Reset", "リセット"),
            "warmth" to listOf("色温", "Warmth", "色温度"),
            "saturation" to listOf("饱和度", "Sat", "彩度"),
            "brightness" to listOf("亮度", "Bright", "明度"),
            "vignette" to listOf("暗角", "Vignette", "ビネット"),
            "grain" to listOf("颗粒", "Grain", "グレイン"),
            "no_photos" to listOf("没有照片", "No photos", "写真なし"),
            "remove_photo" to listOf("移除", "Remove", "削除"),
            "write_hint" to listOf("写点什么…", "Write…", "書く…"),
            "gesture_hint" to listOf("点击翻转 · 缩放 · 长按删除", "tap flip · pinch zoom · long press delete", "タップ反転・ズーム・長押し削除"),
            // ── Onboarding (4 slides) ──
            "onb_title_1" to listOf("策展你的影像", "Curate Your Photos", "写真をキュレーション"),
            "onb_desc_1" to listOf("从图库中挑选照片\n为它们赋予主题、标题与叙述\n让每一组成为独立的视觉篇章",
                "Pick photos from your library\ngive them a theme, title & narrative\nturn each group into a visual story",
                "ライブラリから写真を選び\nテーマとタイトルを付けて\nそれぞれを物語に"),
            "onb_title_2" to listOf("翻转 · 书写 · 聆听", "Flip · Write · Listen", "反転 · 書く · 聴く"),
            "onb_desc_2" to listOf("点击卡片翻转 — 为照片命名、写笔记\n自由调节色彩温度、暗角与颗粒\n搭配背景音乐沉浸观看",
                "Tap to flip cards — name photos, write notes\nadjust color warmth, vignette & grain\nadd background music for immersion",
                "タップで反転 — 写真に名前とメモを\n色温度・ビネット・グレインを調整\nBGMで没入感を"),
            "onb_title_3" to listOf("AI 智能策展", "AI Curation", "AIキュレーション"),
            "onb_desc_3" to listOf("接入 AI 接口\n根据时间、色调与情绪自动分组\n为每组生成诗意的标题与叙述",
                "Connect your AI API key\nlet it group photos by time, mood & tone\ngenerating poetic titles and narratives",
                "AI APIを接続して\n時間・色調・雰囲気で自動グループ化\n詩的なタイトルを生成"),
            "onb_title_4" to listOf("开始探索", "Begin", "はじめる"),
            "onb_desc_4" to listOf("你的私人影像展览空间\n随时策展，随时沉浸",
                "Your personal photo exhibition space\ncurate anytime, immerse anytime",
                "あなただけの写真展示空間\nいつでもキュレーションを"),
            "onb_next" to listOf("继续", "Next", "次へ"),
            "onb_skip" to listOf("跳过", "Skip", "スキップ"),
            "edit_exhibition" to listOf("编辑展览", "Edit Exhibition", "展示を編集"),
            "edit_title" to listOf("标题", "Title", "タイトル"),
            "edit_narrative" to listOf("叙述", "Narrative", "ナラティブ"),
            "edit_theme" to listOf("主题", "Theme", "テーマ"),
            "save_btn" to listOf("保存", "Save", "保存"),
            "replace_photo" to listOf("替换照片", "Replace Photo", "写真を置換"),
            "edit_info_btn" to listOf("编辑信息", "Edit Info", "情報を編集"),
            "delete_btn" to listOf("删除", "Delete", "削除"),
            // ── Onboarding ──
            "onb_enter" to listOf("进入 Gallery Flow", "Enter Gallery Flow", "Gallery Flow へ"),
        )

    private fun lookup(key: String, lang: String): String {
        val idx = when (lang) { "zh" -> 0; "ja" -> 2; else -> 1 }
        return table[key]?.getOrNull(idx) ?: key
    }

    @Composable
    fun remember(ctx: Context): Holder {
        val s = SettingsManager.get(ctx)
        @Suppress("UNUSED_VARIABLE")
        val recomposeKey = s.version  // recompose when language changes
        return Holder(s.language)
    }

    class Holder(private val lang: String) {
        fun get(key: String): String = AppStrings.lookup(key, lang)

        /** Format with %d (Int) or %s (String) placeholders. */
        fun fmt(key: String, vararg args: Any): String {
            var s = AppStrings.lookup(key, lang)
            for (a in args) {
                s = when (a) {
                    is Int -> s.replaceFirst("%d", a.toString())
                    is Long -> s.replaceFirst("%d", a.toString())
                    is String -> s.replaceFirst("%s", a)
                    else -> s
                }
            }
            return s
        }
    }
}
