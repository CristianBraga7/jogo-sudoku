package br.com.dio.ui.app;

import java.awt.Color;
import java.awt.Font;

public final class Theme {
    private Theme() {}

    public static final Color BG = new Color(0xF6F7FB);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_HOVER = new Color(0x1D4ED8);
    public static final Color OUTLINE = new Color(0xD1D5DB);
    public static final Color OUTLINE_STRONG = new Color(0x9CA3AF);
    /** Fundo suave para chips (timer, tags) */
    public static final Color CHIP_BG = new Color(0xF3F4F6);
    /** Mensagem de sucesso / estado ok */
    public static final Color SUCCESS = new Color(0x059669);
    /** Barra superior do jogo */
    public static final Color HEADER_BG = new Color(0xFAFBFC);

    public static final Color CELL_BG = Color.WHITE;
    public static final Color CELL_BG_HIGHLIGHT = new Color(0xEEF2FF);
    public static final Color CELL_BG_SELECTED = new Color(0xDBEAFE);
    public static final Color CELL_BG_SAME_VALUE = new Color(0xF3F4F6);
    public static final Color CELL_BG_ERROR = new Color(0xFEE2E2);
    public static final Color CELL_ERROR = new Color(0xDC2626);
    public static final Color CELL_FIXED = new Color(0x111827);
    public static final Color CELL_USER = new Color(0x2563EB);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_CELL = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_NOTES = new Font("Segoe UI", Font.PLAIN, 10);
}

