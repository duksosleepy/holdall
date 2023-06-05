package com.xor.holdall.data.service.print;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

/**
 * PDFUtils
 */
public class PDFUtils {
    private PDFUtils() {
    }

    public static Point linePrintWithWrap(PDPageContentStream contentStream, float X, float Y, boolean isAlignCenter,
            float columnWidth, String text, PDFont font, int fontSize, float rowHeight) throws IOException {
        ArrayList<String> tokens = TokenizeStringWidthCheckAsPerColumn(text, columnWidth, font, fontSize);
        if (tokens.size() > 1) {
            for (String token : tokens) {
                if (token.startsWith(" ")) {
                    token = token.replaceFirst(" ", "");
                }
                printNewLine(contentStream, X, Y, isAlignCenter, columnWidth, token, font, fontSize);
                Y -= rowHeight;
            }
        } else if (!tokens.isEmpty()) {
            printNewLine(contentStream, X, Y, isAlignCenter, columnWidth, tokens.get(0), font, fontSize);
            Y -= rowHeight;
        }
        return new Point((int) X, (int) Y);
    }

    public static ArrayList<String> TokenizeStringWidthCheckAsPerColumn(String text, float columnWidth, PDFont font,
            int fontSize) throws IOException {
        if (text == null) {
            return new ArrayList<>();
        }

        ArrayList<String> stringArray = new ArrayList<>();
        float counter = 0;
        int beginCount = 0;
        float textSize = (font.getStringWidth(text) / 1000 * fontSize);
        if (textSize > columnWidth) {
            char[] toCharArray = text.toCharArray();
            StringBuilder tempBuilder = new StringBuilder();
            for (char ch : toCharArray) {
                float charSize = (font.getStringWidth("" + ch) / 1000 * fontSize);
                counter = counter + charSize;
                tempBuilder.append(ch);
                if (counter >= columnWidth) {
                    String stringFormed = tempBuilder.toString();
                    String addStringFinal = stringFormed.substring(0,
                            (stringFormed.lastIndexOf(' ') != -1 ? stringFormed.lastIndexOf(' ') : 0));
                    stringArray.add(addStringFinal);
                    beginCount = beginCount + 1;
                    tempBuilder = new StringBuilder();
                    String substring = stringFormed.substring(stringFormed.lastIndexOf(' ') + 1);
                    tempBuilder.append(" ").append(substring);
                    counter = (font.getStringWidth(substring) / 1000 * fontSize);
                }
            }
            stringArray.add(tempBuilder.toString());
        } else {
            stringArray.add(text);
        }
        return stringArray;
    }

    public static void printNewLine(PDPageContentStream contentStream, float X, float Y, boolean isAlignCenter,
            float linewidth, String text, PDFont font, int fontSize) throws IOException {
        contentStream.beginText();
        float textSize;
        if (isAlignCenter) {
            textSize = (font.getStringWidth(text) / 1000 * fontSize);
            contentStream.newLineAtOffset((X + ((linewidth - textSize) / 2)), Y);

        } else {
            contentStream.newLineAtOffset(X, Y);
        }

        contentStream.showText(text);
        contentStream.endText();
    }
}