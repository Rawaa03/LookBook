package com.example.lookbook;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentationResult;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions;

/** Encapsulates on-device ML Kit subject segmentation. */
public final class BackgroundRemovalProcessor implements AutoCloseable {
    private final SubjectSegmenter segmenter = SubjectSegmentation.getClient(
            new SubjectSegmenterOptions.Builder().enableForegroundBitmap().build());

    public void process(Context context, Uri photo, OnSuccessListener<Bitmap> onSuccess, OnFailureListener onFailure) {
        try {
            InputImage image = InputImage.fromFilePath(context, photo);
            segmenter.process(image)
                    .addOnSuccessListener((SubjectSegmentationResult result) -> onSuccess.onSuccess(result.getForegroundBitmap()))
                    .addOnFailureListener(onFailure);
        } catch (Exception error) {
            onFailure.onFailure(error);
        }
    }

    @Override public void close() { segmenter.close(); }
}
