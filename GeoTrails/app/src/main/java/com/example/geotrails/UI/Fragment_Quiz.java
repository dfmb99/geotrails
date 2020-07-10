package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Game.QuestionDTO;
import com.example.geotrails.Utils.Game.QuizzDTO;
import com.example.geotrails.Utils.TimerTask;
import com.example.geotrails.Utils.UserUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Fragment_Quiz extends Fragment {

    private List<Long> questions;
    private int counter;
    int rightAnswer;

    int correctAnswers, wrongAnswers;

    private Button answer1, answer2, answer3, answer4;
    private TextView question, answerCounter;
    private View mView;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.quiz, container, false);
        counter = correctAnswers = wrongAnswers = 0;

        question = mView.findViewById(R.id.question);
        answer1 = mView.findViewById(R.id.answer1);
        answer2 = mView.findViewById(R.id.answer2);
        answer3 = mView.findViewById(R.id.answer3);
        answer4 = mView.findViewById(R.id.answer4);
        answerCounter = mView.findViewById(R.id.answer_counter);

        initDialog();
        return mView;
    }

    private void initDialog() {
        question.setVisibility(View.INVISIBLE);
        answer1.setVisibility(View.INVISIBLE);
        answer2.setVisibility(View.INVISIBLE);
        answer3.setVisibility(View.INVISIBLE);
        answer4.setVisibility(View.INVISIBLE);
        answerCounter.setVisibility(View.INVISIBLE);

        AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
        dialog.setTitle("Enter the code to the quiz:");

        View mView = getLayoutInflater().inflate(R.layout.dialog_quiz, null);

        final EditText quizzCode = mView.findViewById(R.id.quiz_code);

        dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @SuppressLint("StringFormatMatches")
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    long code = Long.parseLong(quizzCode.getText().toString());

                    SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                    String retrievedToken = sharedPref.getString("TOKEN", "");

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                    headers.add("User-Agent", "android");
                    headers.add("Authorization", retrievedToken);

                    MyTaskParams params = new MyTaskParams("/rest/quizz/" + code, HttpMethod.GET, "", headers, QuizzDTO.class);


                    ResponseEntity<QuizzDTO> r = new RestTask<QuizzDTO>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {

                        questions = r.getBody().getQuestions();
                        question.setVisibility(View.VISIBLE);
                        answer1.setVisibility(View.VISIBLE);
                        answer2.setVisibility(View.VISIBLE);
                        answer3.setVisibility(View.VISIBLE);
                        answer4.setVisibility(View.VISIBLE);
                        answerCounter.setVisibility(View.VISIBLE);
                        generateQuestion(questions.get(counter));

                    } else if (r.getStatusCode().value() == 404) {
                        Toast.makeText(getContext(), getResources().getString(R.string.NoQuizzCode, code), Toast.LENGTH_LONG).show();
                        startActivity(new Intent(getActivity(), Activity_MainPage.class));
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(getActivity(), Activity_MainPage.class));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        dialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                startActivity(new Intent(getActivity(), Activity_MainPage.class));
            }
        });

        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                dialog.cancel();
                startActivity(new Intent(getActivity(), Activity_MainPage.class));
            }
        });

        dialog.setView(mView);
        dialog.show();
    }

    @SuppressLint("StringFormatMatches")
    private void generateQuestion(Long questionId) {

        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/question/" + questionId, HttpMethod.GET, "", headers, QuestionDTO.class);

        try {
            ResponseEntity<QuestionDTO> r = new RestTask<QuestionDTO>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                QuestionDTO q = r.getBody();

                rightAnswer = q.getRight();

                question.setText(q.getQuestion());
                answer1.setText(q.getAnswers().get(0));
                answer2.setText(q.getAnswers().get(1));
                answer3.setText(q.getAnswers().get(2));
                answer4.setText(q.getAnswers().get(3));
                answerCounter.setText(String.format("Pergunta %d/%d", counter, questions.size()));

                counter++;

                eventListeners();

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }


    }

    @SuppressLint("StringFormatMatches")
    private void endOfQuizz() {
        View mView2 = getLayoutInflater().inflate(R.layout.dialog_quizz_end, null);

        AlertDialog.Builder endDialog = new AlertDialog.Builder(getContext());
        endDialog.setTitle(getResources().getString(R.string.quizzFinalDialog));
        TextView quizzResults = mView2.findViewById(R.id.quizz_result);
        quizzResults.setText(getResources().getString(R.string.quizzfinalResults, correctAnswers, wrongAnswers));

        endDialog.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                startActivity(new Intent(getActivity(), Activity_MainPage.class));
            }
        });

        endDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                dialog.cancel();
                startActivity(new Intent(getActivity(), Activity_MainPage.class));
            }
        });

        endDialog.setView(mView2);
        endDialog.show();
    }

    private void blockAllAnswers() {
        TimerTask.blockButton(answer1, 2000);
        TimerTask.blockButton(answer2, 2000);
        TimerTask.blockButton(answer3, 2000);
        TimerTask.blockButton(answer4, 2000);
    }

    @SuppressLint("ResourceType")
    private void eventListeners() {

        final Handler handler = new Handler();

        answer1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 0) {
                    Toast.makeText(getContext(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    wrongAnswers++;
                    Toast.makeText(getContext(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuizz();
                    }
                }, 2000);   //5 seconds
            }
        });

        answer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 1) {
                    Toast.makeText(getContext(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    wrongAnswers++;
                    Toast.makeText(getContext(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuizz();
                    }
                }, 2000);   //5 seconds
            }
        });

        answer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 2) {
                    Toast.makeText(getContext(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    wrongAnswers++;
                    Toast.makeText(getContext(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuizz();
                    }
                }, 2000);   //5 seconds
            }
        });

        answer4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 3) {
                    Toast.makeText(getContext(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    wrongAnswers++;
                    Toast.makeText(getContext(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuizz();
                    }
                }, 2000);   //5 seconds
            }
        });
    }
}