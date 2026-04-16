package ru.tarasova.myapplication;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.io.File;

public class ImageDetailFragment extends DialogFragment {
    private static final String ARG_PHOTO_FILE_PATH = "photo_file_path";

    private File mPhotoFile;
    private ImageView mImageView;

    public static ImageDetailFragment newInstance(File photoFile) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_FILE_PATH, photoFile.getPath());
        ImageDetailFragment fragment = new ImageDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, android.R.style.Theme_Black_NoTitleBar_Fullscreen);

        String path = getArguments().getString(ARG_PHOTO_FILE_PATH);
        if (path != null) {
            mPhotoFile = new File(path);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Создаём простой ImageView программно (можно также создать XML-макет)
        ImageView imageView = new ImageView(getContext());
        imageView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setBackgroundColor(getResources().getColor(android.R.color.black));
        mImageView = imageView;

        return imageView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (mPhotoFile != null && mPhotoFile.exists()) {
            // Масштабируем изображение под размер экрана
            Bitmap bitmap = PictureUtils.getScaledBitmap(mPhotoFile.getPath(), getActivity());
            mImageView.setImageBitmap(bitmap);

            // Закрываем диалог при нажатии на изображение
            mImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
        } else {
            dismiss();
        }
    }
}