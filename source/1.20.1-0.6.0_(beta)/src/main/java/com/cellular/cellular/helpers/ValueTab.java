package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.List;

public class ValueTab<T> {
    private final List<List<T>> pages = new ArrayList<>();
    private final int lineCount;

    protected int lastLine = 0;

    public ValueTab(int lineCount, List<List<T>> pages) {
        this.lineCount = lineCount;

        for (List<T> lines : pages) {
            List<T> page = new ArrayList<>(lineCount);
            int size = lines.size();

            for (int i = 0; i < lineCount; i++) {
                T line = i < size ? lines.get(i) : null;
                page.add(line);
            }

            this.pages.add(page);
        }
    }

    public ValueTab(int lineCount) {
        this(lineCount, new ArrayList<>());
    }

    public void addPage() {
        List<T> lines = new ArrayList<>(lineCount);
        for (int i = 0; i < lineCount; i++) {
            lines.add(null);
        }
        pages.add(lines);
    }

    public void removePage(int page) {
        if (pages.isEmpty()) return;
        pages.remove(clampPageIndex(page));
    }

    public void setText(int page, int line, T value) {
        if (pages.isEmpty()) {
            addPage();
            page = 0;
        }
        int index = clampLine(line); //getIndexForLine(isLeftColumn, line);
        pages.get(clampPageIndex(page)).set(index, value);

        lastLine = index + 1;
    }

    public void setText(int line, T value) {
        setText(pages.size() - 1, line, value);
    }

    public void addText(T value) {
        if (pages.isEmpty()) {
            addPage();
            pages.get(0).set(0, value);
            lastLine = 1;
            return;
        }
        List<T> lines = pages.get(pages.size() - 1);
        if (lineCount > lastLine) {
            lines.set(lastLine, value);
            lastLine++;
            return;
        }

        addPage();
        pages.get(pages.size() - 1).set(0, value);
        lastLine = 1;
    }

    public void addSpace() {
        lastLine++;
    }

    public void eraseText(int page, int line) {
        if (pages.size() == 0) return;
        int index = clampLine(line); //getIndexForLine(isLeftColumn, line);
        pages.get(clampPageIndex(page)).set(index, null);
        if (index == lastLine - 1) lastLine--;
    }

    public void eraseText(int line) {
        eraseText(pages.size() - 1, line);
    }

    public void eraseLastText() {
        if (pages.size() == 0) return;
        List<T> page = pages.get(pages.size() - 1);
        pages.set(lastLine - 1, null);
        lastLine--;
    }

    public int clampLine(int line) {
        return Math.min(lineCount, Math.max(line, 0));
    }

    public int getLineCount() {
        return lineCount;
    }

    public int getPageCount() {
        return pages.size();
    }

    public List<T> getLines(int page) {
        if (pages.size() == 0) return new ArrayList<>();
        List<T> lines = pages.get(clampPageIndex(page));
        List<T> output = new ArrayList<>();

        for (T line : lines) {
            output.add(line);
        }
        return output;
    }

    public List<List<T>> getPages() {
        List<List<T>> output = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) output.add(getLines(i));
        return output;
    }

    private int clampPageIndex(int page) {
        return Math.min(pages.size() - 1, Math.max(page, 0));
    }
}
