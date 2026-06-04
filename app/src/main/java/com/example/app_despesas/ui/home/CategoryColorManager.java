package com.example.app_despesas.ui.home;

import android.graphics.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Gerencia as cores associadas a cada categoria de despesa/receita.
 * Cada categoria tem uma cor única e consistente em todo o app.
 */
public class CategoryColorManager {

    private static final Map<String, Integer> CATEGORY_COLORS = new HashMap<>();

    static {
        // Definir cores específicas para cada categoria
        CATEGORY_COLORS.put("Alimentação", Color.parseColor("#FF7043"));      // Deep Orange
        CATEGORY_COLORS.put("Transporte", Color.parseColor("#29B6F6"));       // Light Blue
        CATEGORY_COLORS.put("Saúde", Color.parseColor("#EF5350"));            // Red
        CATEGORY_COLORS.put("Educação", Color.parseColor("#AB47BC"));         // Purple
        CATEGORY_COLORS.put("Lazer", Color.parseColor("#FFA726"));            // Orange
        CATEGORY_COLORS.put("Eletrônicos", Color.parseColor("#66BB6A"));      // Light Green
        CATEGORY_COLORS.put("Esportes", Color.parseColor("#26C6DA"));         // Cyan
        CATEGORY_COLORS.put("Roupas", Color.parseColor("#EC407A"));           // Pink
        CATEGORY_COLORS.put("Viagens", Color.parseColor("#5C6BC0"));          // Indigo
        CATEGORY_COLORS.put("Investimentos", Color.parseColor("#4CAF50"));    // Green
        CATEGORY_COLORS.put("Casa", Color.parseColor("#8D6E63"));             // Brown
        CATEGORY_COLORS.put("Comida e bebida", Color.parseColor("#FF6F00"));  // Orange Accent
        CATEGORY_COLORS.put("Contas e serviços", Color.parseColor("#7E57C2"));// Deep Purple
        CATEGORY_COLORS.put("Impostos", Color.parseColor("#D32F2F"));         // Dark Red
        CATEGORY_COLORS.put("Supermercado", Color.parseColor("#FFA726"));     // Orange
        CATEGORY_COLORS.put("Taxas", Color.parseColor("#F4511E"));            // Deep Orange
        CATEGORY_COLORS.put("Receitas", Color.parseColor("#4CAF50"));         // Green
        CATEGORY_COLORS.put("Outros", Color.parseColor("#9E9E9E"));           // Grey
    }

    /**
     * Retorna a cor associada a uma categoria específica.
     * @param categoria Nome da categoria
     * @return Cor em formato int (Color)
     */
    public static int getColorForCategory(String categoria) {
        if (categoria == null) {
            return Color.parseColor("#9E9E9E"); // Grey padrão
        }

        Integer color = CATEGORY_COLORS.get(categoria);
        if (color != null) {
            return color;
        }

        // Se a categoria não estiver mapeada, retornar cinza
        return Color.parseColor("#9E9E9E");
    }

    /**
     * Retorna todas as cores disponíveis em ordem
     * @return Array de cores
     */
    public static int[] getAllColors() {
        return new int[]{
                Color.parseColor("#FF7043"),  // Deep Orange
                Color.parseColor("#29B6F6"),  // Light Blue
                Color.parseColor("#EF5350"),  // Red
                Color.parseColor("#AB47BC"),  // Purple
                Color.parseColor("#FFA726"),  // Orange
                Color.parseColor("#66BB6A"),  // Light Green
                Color.parseColor("#26C6DA"),  // Cyan
                Color.parseColor("#EC407A"),  // Pink
                Color.parseColor("#5C6BC0"),  // Indigo
                Color.parseColor("#4CAF50"),  // Green
                Color.parseColor("#8D6E63"),  // Brown
                Color.parseColor("#FF6F00"),  // Orange Accent
                Color.parseColor("#7E57C2"),  // Deep Purple
                Color.parseColor("#D32F2F"),  // Dark Red
                Color.parseColor("#F4511E"),  // Deep Orange
                Color.parseColor("#9E9E9E")   // Grey
        };
    }

    /**
     * Retorna um drawable resource ID baseado na categoria
     * @param categoria Nome da categoria
     * @return Resource ID do drawable
     */
    public static int getDrawableForCategory(String categoria) {

        int color = getColorForCategory(categoria);

        // Mapear cores para drawables existentes ou usar um padrão
        if (color == Color.parseColor("#4CAF50")) {
            return android.R.drawable.presence_online; // Verde
        } else if (color == Color.parseColor("#EF5350") ||
                color == Color.parseColor("#D32F2F") ||
                color == Color.parseColor("#F4511E")) {
            return android.R.drawable.presence_busy; // Vermelho
        } else if (color == Color.parseColor("#FFA726") ||
                color == Color.parseColor("#FF7043") ||
                color == Color.parseColor("#FF6F00")) {
            return android.R.drawable.presence_away; // Laranja
        } else {
            return android.R.drawable.presence_invisible; // Padrão
        }
    }
}
