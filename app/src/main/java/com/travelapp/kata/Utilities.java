package com.travelapp.kata;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnCancelListener;
import android.graphics.drawable.AnimationDrawable;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup.LayoutParams;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class Utilities {
	private static final String TAG = Utilities.class.getSimpleName();

	public static int getPixelToDp(Context context, int pixel) {
		float dp = 0;
		try {
			DisplayMetrics metrics = context.getResources().getDisplayMetrics();
			dp = pixel / (metrics.densityDpi / 160f);
		} catch (Exception e) {
			
		}
		return (int) dp;
	}

	public static int getDpToPixel(Context context, int DP) {
		float px = 0;
		try {
			px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, DP, context.getResources().getDisplayMetrics());
		} catch (Exception e) {
			
		}
		return (int) px;
	}	
	
//	Loading Dialog..
	private static SpinnerDialog mSpinnerDialog = null;

	public static void showSpinner(Context context) {
		if (mSpinnerDialog != null) {
			hideSpinner();
		}

		mSpinnerDialog = new SpinnerDialog(context, R.style.LoadingDialog);
		mSpinnerDialog.setCancelable(true);
		mSpinnerDialog.setOnCancelListener(new OnCancelListener() {
			@Override
			public void onCancel(DialogInterface dialog) {
				if (mSpinnerDialog != null && mSpinnerDialog.isShowing())
					hideSpinner();
			}
		});
		mSpinnerDialog.show();
	}

	public static void hideSpinner() {
		if (mSpinnerDialog != null) {
			mSpinnerDialog.dismiss();
			mSpinnerDialog = null;
		}
	}


	private static AnimationDrawable mSpinnerDialogAnimation = null;

	private static class SpinnerDialog extends Dialog {
		public SpinnerDialog(final Context context, final int theme) {
			super(context, theme);

			WindowManager.LayoutParams params = getWindow().getAttributes();
			params.gravity = Gravity.CENTER;
			getWindow().setAttributes(params);

			LinearLayout linearLayout = new LinearLayout(context);
			linearLayout.setOrientation(LinearLayout.VERTICAL);
			linearLayout.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
			linearLayout.setGravity(Gravity.CENTER_HORIZONTAL);

			ImageView imageView = new ImageView(context);
			imageView.setLayoutParams(new LayoutParams(getDpToPixel(context, 62), getDpToPixel(context, 62)));
			imageView.setBackgroundResource(R.drawable.loading_animation);
			linearLayout.addView(imageView);

			setContentView(linearLayout);

			mSpinnerDialogAnimation = (AnimationDrawable) imageView.getBackground();
			setOnShowListener(new OnShowListener() {
				@Override
				public void onShow(DialogInterface arg0) {
					Handler handler = new Handler();
					handler.postDelayed(new Runnable() {
						public void run() {
							mSpinnerDialogAnimation.start();
						}
					}, 100);
				}
			});
		}
	}


}
