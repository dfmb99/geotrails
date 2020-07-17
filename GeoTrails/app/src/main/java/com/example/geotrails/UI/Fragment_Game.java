package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Game.QuestionDTO;
import com.example.geotrails.Utils.TimerTask;
import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.Utils.UserUtilList;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Collections;
import java.util.List;

public class Fragment_Game extends Fragment {

    private static final int BLOCKED_TIME = 1000;

    View mView;

    AlertDialog.Builder dialog;

    LinearLayout linearLayout;
    private Button playGame, answer1, answer2, answer3, answer4;
    private TextView question, answerCounter, player1, player1_score, player2, player2_score, player3, player3_score;

    private int counter, rightAnswer, correctAnswers, wrongAnswers;

    private List<Long> questions;

    SharedPreferences sharedPref;
    String retrievedToken, actualUser;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (mView != null)
            return mView;

        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");
        actualUser = sharedPref.getString("USER", "");
        
        if (!isInternetConnected()) {
            recursoIndisponivel();
        } else {

            mView = inflater.inflate(R.layout.page_game, container, false);
            dialog = new AlertDialog.Builder(getActivity());
            playGame = mView.findViewById(R.id.play_game);
            linearLayout = mView.findViewById(R.id.linearlayout);
            player1 = mView.findViewById(R.id.player1);
            player1_score = mView.findViewById(R.id.player1_score);
            player2 = mView.findViewById(R.id.player2);
            player2_score = mView.findViewById(R.id.player2_score);
            player3 = mView.findViewById(R.id.player3);
            player3_score = mView.findViewById(R.id.player3_score);
            playGameListener();
            getUsersScore();
        }
        return mView;
    }

    private void playGameListener() {

        playGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playGame.setVisibility(View.INVISIBLE);
                getGame();
            }
        });

    }

    private void getGame() {
        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/game/", HttpMethod.GET, String.valueOf(10), headers, List.class);
        try {
            ResponseEntity<List<Long>> r = new RestTask<List<Long>>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                counter = correctAnswers = wrongAnswers = 0;
                questions = r.getBody();
                linearLayout.removeView(mView);
                mView = getLayoutInflater().inflate(R.layout.quiz, null);
                linearLayout.addView(mView);
                question = mView.findViewById(R.id.question);
                answer1 = mView.findViewById(R.id.answer1);
                answer2 = mView.findViewById(R.id.answer2);
                answer3 = mView.findViewById(R.id.answer3);
                answer4 = mView.findViewById(R.id.answer4);
                answerCounter = mView.findViewById(R.id.answer_counter);
                question.setVisibility(View.VISIBLE);
                answerCounter.setVisibility(View.VISIBLE);
                generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

    private void generateQuestion(Long questionId) {

        recolorButtons();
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
                int questionsSize = q.getAnswers().size();

                question.setText(q.getQuestion());
                if (questionsSize >= 1) {
                    answer1.setVisibility(View.VISIBLE);
                    answer1.setText(q.getAnswers().get(0));
                } else
                    answer1.setVisibility(View.INVISIBLE);
                if (questionsSize >= 2) {
                    answer2.setVisibility(View.VISIBLE);
                    answer2.setText(q.getAnswers().get(1));
                } else
                    answer2.setVisibility(View.INVISIBLE);
                if (questionsSize >= 3) {
                    answer3.setVisibility(View.VISIBLE);
                    answer3.setText(q.getAnswers().get(2));
                } else
                    answer3.setVisibility(View.INVISIBLE);
                if (questionsSize >= 4) {
                    answer4.setVisibility(View.VISIBLE);
                    answer4.setText(q.getAnswers().get(3));
                } else
                    answer4.setVisibility(View.INVISIBLE);
                answerCounter.setText(String.format(getString(R.string.numberOfQuestion), counter + 1, questions.size()));

                counter++;

                eventListeners();

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

    private void blockAllAnswers() {
        TimerTask.blockButton(answer1, BLOCKED_TIME);
        TimerTask.blockButton(answer2, BLOCKED_TIME);
        TimerTask.blockButton(answer3, BLOCKED_TIME);
        TimerTask.blockButton(answer4, BLOCKED_TIME);
    }

    private void recolorButtons() {
        answer1.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
        answer2.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
        answer3.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
        answer4.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
    }

    private void isCorrect(Button answer, int i) {

        final Handler handler = new Handler();

        handler.postDelayed(new Runnable() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            public void run() {


                if (rightAnswer == i) {
                    final MediaPlayer correctAnswer = MediaPlayer.create(getActivity(), R.raw.correct_answer);
                    correctAnswer.start();
                    Toast.makeText(getActivity(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;

                    if (counter == questions.size()) {
                        questions.size();
                        dialog.setTitle(getString(R.string.gameWin));
                        View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                        TextView msg = v.findViewById(R.id.error_message);
                        msg.setText(String.format(getString(R.string.gamePontuacao), correctAnswers));
                        dialog.setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
                            @RequiresApi(api = Build.VERSION_CODES.O)
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                finishGame();
                            }
                        });
                        dialog.setView(v);
                        dialog.show();
                    } else {
                        generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
                    }
                } else {
                    final MediaPlayer wrongAnswer = MediaPlayer.create(getActivity(), R.raw.wrong_answer);
                    wrongAnswer.start();
                    answer.setBackground(getResources().getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(getActivity(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();

                    dialog.setTitle(getString(R.string.endOfQuiz));
                    View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                    TextView msg = v.findViewById(R.id.error_message);
                    msg.setText(String.format(getString(R.string.gamePontuacao), correctAnswers));
                    dialog.setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
                        @RequiresApi(api = Build.VERSION_CODES.O)
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finishGame();
                        }
                    });
                    dialog.setView(v);
                    dialog.show();
                }
            }
        }, BLOCKED_TIME);

    }

    @SuppressLint("ResourceType")
    private void eventListeners() {
        answer1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                isCorrect(answer1, 0);
            }
        });

        answer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                isCorrect(answer2, 1);
            }
        });

        answer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                isCorrect(answer3, 2);
            }
        });

        answer4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                isCorrect(answer4, 3);
            }
        });

    }

    private void getUsersScore() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/user/all", HttpMethod.GET, "?order=score&orderDir=DESC", headers, UserUtilList.class);
        try {
            ResponseEntity<UserUtilList> r = new RestTask<UserUtilList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                UserUtil[] listUsers = r.getBody().getContents();

                player1.setText(listUsers[0].getUsername());
                player2.setText(listUsers[1].getUsername());
                player3.setText(listUsers[2].getUsername());
                player1_score.setText(String.valueOf(listUsers[0].getScore()));
                player2_score.setText(String.valueOf(listUsers[1].getScore()));
                player3_score.setText(String.valueOf(listUsers[2].getScore()));
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void finishGame() {
        linearLayout.removeView(mView);
        mView = getLayoutInflater().inflate(R.layout.page_game, null);

        actualUser = sharedPref.getString("USER", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);
        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/game/", HttpMethod.PUT, userEncoded + "/" + correctAnswers, headers, Integer.class);
        try {
            ResponseEntity<Integer> r = new RestTask<Integer>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Integer userScore = r.getBody();

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }

        playGame.setVisibility(View.VISIBLE);
        // updates user scores
        getUsersScore();
    }

    private void recursoIndisponivel() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(getString(R.string.recursoIndisponivel))
                .setMessage(getString(R.string.mensagemRecursoIndisponivel))
                .setPositiveButton(getString(R.string.understand), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                })
                .create().show();
    }

    public boolean isInternetConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getActivity().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED)
            return true;
        return false;
    }
}
