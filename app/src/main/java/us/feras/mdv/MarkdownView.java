/*
 * Copyright (c) 2026 Jonathan Nelson <ciasaboark@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package us.feras.mdv;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.github.rjeschke.txtmark.Processor;

/**
 * Lightweight in-tree replacement for the archived MarkdownView library.
 *
 * The app already depends on a WebView-based markdown surface and only uses a
 * small subset of the original library API. Keeping the original package/class
 * name lets the rest of the app compile unchanged while we remove an
 * unresolvable dependency from the build.
 */
public class MarkdownView extends WebView {
    /**
     * Creates the markdown-backed WebView for code paths that instantiate the
     * view directly.
     */
    public MarkdownView(Context context) {
        super(context);
        init();
    }

    /**
     * Creates the markdown-backed WebView for XML inflation paths.
     */
    public MarkdownView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /**
     * Creates the markdown-backed WebView for XML inflation paths that include
     * a style attribute.
     */
    public MarkdownView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /**
     * Applies the stable WebView settings the app expects before any markdown
     * content is loaded.
     */
    private void init() {
        WebSettings settings = getSettings();

        // Markdown content is rendered from trusted in-app strings and assets,
        // so JavaScript is unnecessary and stays disabled.
        settings.setJavaScriptEnabled(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setDomStorageEnabled(false);
    }

    /**
     * Renders markdown content into the underlying WebView.
     *
     * The optional CSS path is preserved because the existing UI depends on the
     * shared asset stylesheet for dialog sizing and typography.
     */
    public void loadMarkdown(String markdown, String cssPath) {
        String renderedMarkdown = Processor.process(markdown == null ? "" : markdown);
        String stylesheetHref = buildStylesheetHref(cssPath);
        String html = "<!DOCTYPE html><html><head><meta charset=\"utf-8\" />"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\" />";

        if (!TextUtils.isEmpty(stylesheetHref)) {
            html += "<link rel=\"stylesheet\" type=\"text/css\" href=\"" + stylesheetHref + "\" />";
        }

        html += "</head><body>" + renderedMarkdown + "</body></html>";

        // Using the asset base URL keeps relative asset references working the
        // same way they did with the archived third-party view.
        loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null);
    }

    /**
     * Normalizes CSS references into an asset-relative href before injecting
     * them into the generated HTML shell.
     */
    private String buildStylesheetHref(String cssPath) {
        if (TextUtils.isEmpty(cssPath)) {
            return null;
        }

        if (cssPath.startsWith("file:///android_asset/")) {
            return cssPath.substring("file:///android_asset/".length());
        }

        return cssPath;
    }
}
