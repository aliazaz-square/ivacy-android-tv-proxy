/*
 * Copyright (c) 2012-2015 Arne Schwabe
 * Distributed under the GNU GPL v2 with additional terms. For full terms see the file doc/LICENSE.txt
 */

package com.ivacy.common.fragments;


import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Html;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

/**
 * A simple {@link android.app.Fragment} subclass.
 */
public class AlertDialogFragment extends DialogFragment {

    private static final String MASSAGE = "massage";
    private static final String TITLE = "title";
    private static final String TXT_POSITIVE = "txt_positive";
    private static final String TXT_NEG = "txt_neg";
    private static final String IS_NEGATIVE_BUTTON = "IS_NEGATIVE_BUTTON";
    private static String IS_NEGATIVE_BUTTON_IMPLEMENTED;
    private static DialogClickListener mDialogClickListener;
    private static DialogListener mDialogListener;
    private String mMessage, mTxtPositive, mTxtNegative;
    private boolean mIsNegativeButton;
    private boolean mIsNegativeButtonImplemented;
    private String mTxtTitle;

    public static AlertDialogFragment newInstance(String message, String positiveButtonText, String negativeButtonTet, DialogClickListener dialogClickListener) {
        AlertDialogFragment frag = new AlertDialogFragment();
        Bundle args = new Bundle();
        args.putString(MASSAGE, message);
        args.putString(TXT_POSITIVE, positiveButtonText);
        args.putString(TXT_NEG, negativeButtonTet);
        args.putBoolean(IS_NEGATIVE_BUTTON, true);
        frag.setArguments(args);
        mDialogClickListener = dialogClickListener;
        return frag;
    }


    public static AlertDialogFragment newInstance(String title, String message, String positiveButtonText,
                                                  String negativeButtonTet,
                                                  DialogListener listener) {
        AlertDialogFragment frag = new AlertDialogFragment();
        Bundle args = new Bundle();
        args.putString(MASSAGE, message);
        args.putString(TITLE, title);
        args.putString(TXT_POSITIVE, positiveButtonText);
        args.putString(TXT_NEG, negativeButtonTet);
        args.putBoolean(IS_NEGATIVE_BUTTON, true);
        args.putBoolean(IS_NEGATIVE_BUTTON_IMPLEMENTED, true);
        frag.setArguments(args);
        mDialogListener = listener;
        return frag;
    }


    public static AlertDialogFragment newInstance(String message, String positiveButtonText, DialogClickListener dialogClickListener) {
        AlertDialogFragment frag = new AlertDialogFragment();
        Bundle args = new Bundle();
        args.putString(MASSAGE, message);
        args.putString(TITLE, "");
        args.putString(TXT_POSITIVE, positiveButtonText);
        args.putBoolean(IS_NEGATIVE_BUTTON, false);
        frag.setArguments(args);
        mDialogClickListener = dialogClickListener;
        return frag;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (getArguments() != null) {
            mMessage = getArguments().getString(MASSAGE);
            mTxtPositive = getArguments().getString(TXT_POSITIVE);
            mTxtNegative = getArguments().getString(TXT_NEG);
            mIsNegativeButton = getArguments().getBoolean(IS_NEGATIVE_BUTTON);
            mIsNegativeButtonImplemented = getArguments().getBoolean(IS_NEGATIVE_BUTTON_IMPLEMENTED);
            mTxtTitle = getArguments().getString(TITLE);
            if (mTxtTitle == null)
                mTxtTitle = "Alert";
        }
        setCancelable(false);
        if (mIsNegativeButton) {
            return new AlertDialog.Builder(getActivity())
                    //.setIcon(R.drawable)
                    .setTitle(mTxtTitle)
                    .setMessage(mMessage)
                    .setPositiveButton(mTxtPositive,
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int whichButton) {
                                    if (mIsNegativeButtonImplemented)
                                        mDialogListener.onPositiveButtonClick();
                                    else
                                        mDialogClickListener.onPositiveButtonClick();

                                    dismiss();

                                }
                            }
                    )
                    .setNegativeButton(mTxtNegative,
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int whichButton) {
                                    if (mIsNegativeButtonImplemented)
                                        mDialogListener.onNegativeButtonClick();
                                    else
                                        dismiss();
                                }
                            }
                    )
                    .create();
        } else {
            return new AlertDialog.Builder(getActivity())
                    //.setIcon(R.drawable)
                    .setTitle(Html.fromHtml("Alert!"))
                    .setMessage(Html.fromHtml(mMessage))
                    .setPositiveButton(mTxtPositive,
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int whichButton) {
                                    mDialogClickListener.onPositiveButtonClick();
                                    dismiss();

                                }
                            }
                    )
                    .create();

        }

    }

}
