package com.example.kiemtra.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.kiemtra.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * View thuần hiển thị: tạo các ô bằng Java, nhận trạng thái từ Controller.
 * Không giữ lượt chơi, không kiểm tra nước đi hoặc luật thắng.
 */
public class CaroBoardView extends LinearLayout {
    private final int side;
    private final Button[][] cells;
    private final TextView status;
    private final MaterialCardView statusCard;

    /** cellListener nhận ô được chạm; tag của ô vẫn là row * side + col. */
    public CaroBoardView(Context context, int cellSize, int side,
                         OnClickListener cellListener, OnClickListener newGameListener) {
        super(context);
        this.side = side;
        setOrientation(VERTICAL);

        statusCard = card(R.color.toolbox_hero, 24, false);
        LinearLayout statusContent = new LinearLayout(context);
        statusContent.setOrientation(VERTICAL);
        statusContent.setPadding(dp(20), dp(20), dp(20), dp(20));
        TextView eyebrow = text(R.string.caro_ui_current_game, 12,
                R.color.toolbox_hero_muted, false);
        eyebrow.setLetterSpacing(0.08f);
        statusContent.addView(eyebrow, fullWidth(0));

        status = text(0, 30, R.color.toolbox_on_hero, true);
        status.setId(R.id.caro_status);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        statusContent.addView(status, fullWidth(8));
        statusContent.addView(text(R.string.caro_ui_rule, 14,
                R.color.toolbox_hero_muted, false), fullWidth(8));
        statusCard.addView(statusContent, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(statusCard, fullWidth(0));

        MaterialCardView legendCard = card(R.color.toolbox_surface, 16, true);
        LinearLayout legend = new LinearLayout(context);
        legend.setOrientation(HORIZONTAL);
        legend.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams firstPlayer = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
        firstPlayer.setMarginEnd(dp(12));
        legend.addView(playerLegend(R.string.caro_ui_symbol_x,
                R.string.caro_ui_player_x, R.color.toolbox_primary), firstPlayer);
        legend.addView(playerLegend(R.string.caro_ui_symbol_o,
                R.string.caro_ui_player_o, R.color.toolbox_accent),
                new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        legendCard.addView(legend, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(legendCard, fullWidth(16));

        TextView boardTitle = text(0, 18, R.color.toolbox_text, true);
        boardTitle.setText(context.getString(R.string.caro_ui_board, side, side));
        ViewCompat.setAccessibilityHeading(boardTitle, true);
        addView(boardTitle, fullWidth(24));
        TextView panHint = text(R.string.caro_ui_pan_hint, 14, R.color.toolbox_muted, false);
        addView(panHint, fullWidth(8));

        MaterialCardView boardCard = card(R.color.toolbox_surface, 16, true);
        HorizontalScrollView boardScroll = new HorizontalScrollView(context);
        boardScroll.setId(R.id.caro_board_scroll);
        boardScroll.setHorizontalScrollBarEnabled(true);
        boardScroll.setHorizontalFadingEdgeEnabled(true);
        boardScroll.setFadingEdgeLength(dp(16));

        GridLayout grid = new GridLayout(context);
        grid.setRowCount(side);
        grid.setColumnCount(side);
        grid.setPadding(dp(8), dp(8), dp(8), dp(8));
        // Ô luôn có vùng chạm tối thiểu 48dp; bàn cờ rộng được cuộn ngang.
        int margin = dp(2);
        int markSpace = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
                32, getResources().getDisplayMetrics()));
        int cellInner = Math.max(Math.max(dp(48), markSpace),
                Math.min(dp(56), cellSize - 2 * margin));
        cells = new Button[side][side];
        for (int row = 0; row < side; row++) {
            for (int col = 0; col < side; col++) {
                MaterialButton cell = new MaterialButton(context);
                cell.setMinWidth(0);
                cell.setMinimumWidth(0);
                cell.setMinHeight(0);
                cell.setMinimumHeight(0);
                cell.setInsetTop(0);
                cell.setInsetBottom(0);
                cell.setPadding(0, 0, 0, 0);
                cell.setCornerRadius(dp(8));
                cell.setStrokeWidth(dp(1));
                cell.setStrokeColor(ColorStateList.valueOf(color(R.color.toolbox_field_outline)));
                cell.setBackgroundTintList(ColorStateList.valueOf(color(R.color.toolbox_surface)));
                cell.setRippleColor(ColorStateList.valueOf(color(R.color.toolbox_border)));
                cell.setTextColor(color(R.color.toolbox_primary));
                cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                cell.setTypeface(null, Typeface.BOLD);
                cell.setTag(row * side + col);
                cell.setContentDescription(emptyCellDescription(row, col));
                cell.setOnClickListener(cellListener);
                cells[row][col] = cell;

                GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                        GridLayout.spec(row), GridLayout.spec(col));
                params.width = cellInner;
                params.height = cellInner;
                params.setMargins(margin, margin, margin, margin);
                grid.addView(cell, params);
            }
        }
        boardScroll.addView(grid, new HorizontalScrollView.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        boardScroll.addOnLayoutChangeListener((v, left, top, right, bottom,
                                               oldLeft, oldTop, oldRight, oldBottom) ->
                panHint.setVisibility(grid.getMeasuredWidth() > right - left
                        ? View.VISIBLE : View.GONE));
        boardCard.addView(boardScroll, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(boardCard, fullWidth(12));

        MaterialButton newGame = new MaterialButton(context);
        newGame.setId(R.id.caro_new_game);
        newGame.setText(R.string.caro_new_game);
        newGame.setIconResource(R.drawable.caro_ic_reset);
        newGame.setIconTint(ColorStateList.valueOf(color(R.color.toolbox_on_primary)));
        newGame.setOnClickListener(newGameListener);
        addView(newGame, fullWidth(24));
        TextView newGameHint = text(R.string.caro_ui_new_game_hint, 14,
                R.color.toolbox_muted, false);
        newGameHint.setGravity(Gravity.CENTER);
        addView(newGameHint, fullWidth(12));
    }

    private MaterialCardView card(int colorResource, int radiusDp, boolean outlined) {
        MaterialCardView card = new MaterialCardView(getContext());
        card.setRadius(dp(radiusDp));
        card.setCardElevation(0);
        card.setCardBackgroundColor(color(colorResource));
        card.setStrokeWidth(outlined ? dp(1) : 0);
        card.setStrokeColor(color(R.color.toolbox_border));
        return card;
    }

    private LinearLayout playerLegend(int symbolResource, int labelResource, int colorResource) {
        LinearLayout player = new LinearLayout(getContext());
        player.setOrientation(HORIZONTAL);
        player.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text(symbolResource, 24, colorResource, true);
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        player.addView(mark);
        LayoutParams labelParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
        labelParams.setMarginStart(dp(10));
        player.addView(text(labelResource, 14, R.color.toolbox_muted, false), labelParams);
        return player;
    }

    private TextView text(int resource, int sizeSp, int colorResource, boolean bold) {
        TextView text = new TextView(getContext());
        if (resource != 0) {
            text.setText(resource);
        }
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        text.setTextColor(color(colorResource));
        if (bold) {
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }
        return text;
    }

    private LayoutParams fullWidth(int topMarginDp) {
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMarginDp);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int color(int resource) {
        return ContextCompat.getColor(getContext(), resource);
    }

    private String emptyCellDescription(int row, int col) {
        return getContext().getString(R.string.caro_ui_empty_cell, row + 1, col + 1);
    }

    public void setStatus(String text, int backgroundColor) {
        status.setText(text);
        statusCard.setCardBackgroundColor(backgroundColor);
    }

    public void setCell(int row, int col, int textColor, String text) {
        cells[row][col].setTextColor(textColor);
        cells[row][col].setText(text);
        cells[row][col].setContentDescription(getContext().getString(
                R.string.caro_ui_marked_cell, row + 1, col + 1, text));
    }

    public void enableCells(boolean enable) {
        for (Button[] rowCells : cells) {
            for (Button cell : rowCells) {
                cell.setEnabled(enable);
            }
        }
    }

    public void clearCells() {
        for (int row = 0; row < side; row++) {
            for (int col = 0; col < side; col++) {
                cells[row][col].setText("");
                cells[row][col].setContentDescription(emptyCellDescription(row, col));
            }
        }
    }
}
