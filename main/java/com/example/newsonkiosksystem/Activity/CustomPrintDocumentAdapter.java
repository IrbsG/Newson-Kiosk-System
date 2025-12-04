package com.example.newsonkiosksystem.Activity;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;

import java.io.FileOutputStream;
import java.io.IOException;

public class CustomPrintDocumentAdapter extends PrintDocumentAdapter {

    private final Context context;
    private final String content;
    private PdfDocument pdfDocument;

    public CustomPrintDocumentAdapter(Context context, String content) {
        this.context = context;
        this.content = content;
    }

    @Override
    public void onStart() {

    }

    @Override
    public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                         CancellationSignal cancellationSignal,
                         LayoutResultCallback callback, Bundle extras) {

        pdfDocument = new PdfDocument();
        if (cancellationSignal.isCanceled()) {
            callback.onLayoutCancelled();
            return;
        }

        PrintDocumentInfo info = new PrintDocumentInfo.Builder("QRCodeDetails.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .build();

        callback.onLayoutFinished(info, true);
    }

    @Override
    public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                        CancellationSignal cancellationSignal, WriteResultCallback callback) {

        PdfDocument.Page page = pdfDocument.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
        if (cancellationSignal.isCanceled()) {
            pdfDocument.close();
            pdfDocument = null;
            callback.onWriteCancelled();
            return;
        }

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        paint.setTextSize(12);
        int x = 50, y = 50;
        for (String line : content.split("\n")) {
            canvas.drawText(line, x, y, paint);
            y += 20;
        }

        pdfDocument.finishPage(page);

        try (FileOutputStream fos = new FileOutputStream(destination.getFileDescriptor())) {
            pdfDocument.writeTo(fos);
            callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
        } catch (IOException e) {
            callback.onWriteFailed(e.toString());
        } finally {
            pdfDocument.close();
            pdfDocument = null;
        }
    }

    @Override
    public void onFinish() {
        // Optional: Clean up resources here if needed
    }
}