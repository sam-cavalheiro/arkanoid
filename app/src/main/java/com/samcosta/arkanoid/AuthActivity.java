package com.samcosta.arkanoid;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

// TODO: Implementar try again do erro do google
public class AuthActivity extends AppCompatActivity {
    private static final int NONE_SCREEN = -1;
    private static final int GOOGLE_ERROR_SCREEN = 0;
    private static final int LOGIN_OR_REGISTER_SCREEN = 1;
    private static final int ALREADY_LOGGED_IN_SCREEN = 2;
    private static final int REGISTER_INSERT_NAME_SCREEN = 3;

    private class AuthScreen{
        public View[] views;

        public AuthScreen(View[] views){
            this.views = views;
        }
    }

    private AuthScreen[] screens;

    private EditText emailEditText;
    private EditText passEditText;
    private EditText nameEditText;
    //private View logoutButtonView;
    private View loginButtonView;
    private View registerButtonView;
    private View confirmRegisterButtonView;
    private View cancelRegisterButtonView;
    private int score;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        score = getIntent().getIntExtra("score", -1);

        emailEditText = findViewById(R.id.emailEditText);
        passEditText = findViewById(R.id.passwordEditText);
        nameEditText = findViewById(R.id.nameEditText);
        loginButtonView = findViewById(R.id.loginButton);
        registerButtonView = findViewById(R.id.registerButton);
        //logoutButtonView = findViewById(R.id.logoutButton);
        confirmRegisterButtonView = findViewById(R.id.confirmRegisterButton);
        cancelRegisterButtonView = findViewById(R.id.cancelRegisterButton);

        screens = new AuthScreen[4];
        screens[GOOGLE_ERROR_SCREEN] = new AuthScreen(new View[] {
                findViewById(R.id.googleErrortextView),
                findViewById(R.id.tryAgainButton)
        });
        screens[LOGIN_OR_REGISTER_SCREEN] = new AuthScreen(new View[] {
                emailEditText,
                passEditText,
                loginButtonView,
                registerButtonView
        });
        screens[ALREADY_LOGGED_IN_SCREEN] = new AuthScreen(new View[] {
                emailEditText,
                passEditText,
                findViewById(R.id.logoutButton)
                //logoutButtonView
        });
        screens[REGISTER_INSERT_NAME_SCREEN] = new AuthScreen(new View[] {
                nameEditText,
                findViewById(R.id.registerTextView),
                confirmRegisterButtonView,
                cancelRegisterButtonView
        });

        refreshScreenBasedInServicesStatus(NONE_SCREEN);
    }

    @Override
    public void onBackPressed() {
        if (nameEditText.getVisibility() == View.VISIBLE){
            if (cancelRegisterButtonView.isEnabled())
                cancelRegister();
        }
        else {
            super.onBackPressed();
        }
    }

    private void refreshScreenBasedInServicesStatus(int currentScreen){
        if (!areServicesOK()) {
            // Exibir erro e parar o método
            switchScreen(currentScreen, GOOGLE_ERROR_SCREEN);
            return;
        }

        // Se o jogador for anônimo ou se veio da tela inicial (se não há nova pontuação)
        if (score == -1 || isAnonymous()){
            // Habilitar campos para preenchimento de dados (email e senha)
            if (isAnonymous()){
                switchScreen(currentScreen, LOGIN_OR_REGISTER_SCREEN);
            }
            else{
                // Preenchendo e desabilitando campo de email e senha
                switchScreen(currentScreen, ALREADY_LOGGED_IN_SCREEN);
                emailEditText.setText(FirebaseAuth.getInstance().getCurrentUser().getEmail());
                //findViewById(R.id.logoutButton).setVisibility(View.VISIBLE);
            }
        }
        else{
            successfullyLoggedInAndQuit();
        }
    }

    private boolean areServicesOK() {
        GoogleApiAvailability googleApi = GoogleApiAvailability.getInstance();

        int resultCode = googleApi.isGooglePlayServicesAvailable(this);

        if (resultCode != ConnectionResult.SUCCESS){
            if (googleApi.isUserResolvableError(resultCode)){
                googleApi.getErrorDialog(this, resultCode, 5000).show();
            }

            return false;
        }

        return true;
    }

    private boolean isAnonymous() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null || user.isAnonymous();
    }

    private void successfullyLoggedInAndQuit(){
        Toast.makeText(this, "Conectado(a) com sucesso!", Toast.LENGTH_SHORT).show();

        if (score >= 0) {
            /*DatabaseReference userReference = FirebaseDatabase.getInstance().getReference()
                    .child("onlineUsers")
                    .child(FirebaseAuth.getInstance().getCurrentUser().getUid());
            userReference.keepSynced(false);
            userReference.setValue("online");

            userReference.onDisconnect().removeValue();*/

            Intent intent = new Intent(this, RankingActivity.class);
            intent.putExtra("score", score);
            startActivity(intent);
        }

        finish();
    }

    // Retorna TRUE se houve algum erro nos campos
    private boolean checkFieldsError(){
        String email = emailEditText.getText().toString();

        if (emailEditText.getVisibility() == View.VISIBLE &&
                (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches())){
            Toast.makeText(this, "Insira o email correto!", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (passEditText.getVisibility() == View.VISIBLE && passEditText.getText().toString().length() < 6){
            Toast.makeText(this, "Insira a senha com 6 caracteres!", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (nameEditText.getVisibility() == View.VISIBLE && nameEditText.getText().toString().isEmpty()){
            Toast.makeText(this, "Insira o nome!", Toast.LENGTH_SHORT).show();
            return true;
        }

        return false;
    }

    private void switchScreen(int toDeactiveScreen, int toActiveScreen){
        if (toDeactiveScreen != NONE_SCREEN) {
            for (View v : screens[toDeactiveScreen].views)
                v.setVisibility(View.INVISIBLE);
        }

        if (toActiveScreen != NONE_SCREEN) {
            for (View v : screens[toActiveScreen].views)
                v.setVisibility(View.VISIBLE);
        }

        if (toDeactiveScreen == ALREADY_LOGGED_IN_SCREEN) {
            emailEditText.setEnabled(true);
            passEditText.setEnabled(true);
        }
        if (toActiveScreen == ALREADY_LOGGED_IN_SCREEN) {
            emailEditText.setEnabled(false);
            passEditText.setEnabled(false);
        }
    }

    private void cancelRegister(){
        nameEditText.setText("");
        switchScreen(REGISTER_INSERT_NAME_SCREEN, LOGIN_OR_REGISTER_SCREEN);
    }

    public void command_Login(View v){
        if (checkFieldsError())
            return;

        String email = emailEditText.getText().toString();
        String pass = passEditText.getText().toString();

        loginButtonView.setEnabled(false);
        registerButtonView.setEnabled(false);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            /*if (!task.isSuccessful()){
                Toast.makeText(this, task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }*/

            if (isAnonymous()){
                loginButtonView.setEnabled(true);
                registerButtonView.setEnabled(true);

                Toast.makeText(this, "Falha no login.", Toast.LENGTH_SHORT).show();
                return;
            }

            successfullyLoggedInAndQuit();
        });
    }

    public void command_Register(View v){
        if (checkFieldsError())
            return;

        switchScreen(LOGIN_OR_REGISTER_SCREEN, REGISTER_INSERT_NAME_SCREEN);
    }

    public void command_ConfirmRegister(View v) {
        if (checkFieldsError())
            return;

        String email = emailEditText.getText().toString();
        String pass = passEditText.getText().toString();

        confirmRegisterButtonView.setEnabled(false);
        cancelRegisterButtonView.setEnabled(false);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (!task.isSuccessful()){
                confirmRegisterButtonView.setEnabled(true);
                cancelRegisterButtonView.setEnabled(true);

                Toast.makeText(this, task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser fbUser = auth.getCurrentUser();
            User user = new User(nameEditText.getText().toString(), email);

            FirebaseDatabase.getInstance().getReference()
                    .child("users")
                    .child(fbUser.getUid())
                    .setValue(user);

            successfullyLoggedInAndQuit();

            /*FirebaseInstallations.getInstance().getToken(false).addOnCompleteListener(task2 -> {
                if (task2.isSuccessful()){
                    FirebaseDatabase.getInstance().getReference()
                            .child("users")
                            .child(uid)
                            .child("ficToken").setValue(task2.getResult().getToken());

                    startActivity(new Intent(this, UsersActivity.class));
                }
                else{
                    Log.d(LOG_TAG, "Token não pôde ser obtido.");
                }
            });*/
    });
    }

    public void command_cancelRegister(View v){
        cancelRegister();
    }

    public void command_TryAgainCheckServices(View v){
        refreshScreenBasedInServicesStatus(GOOGLE_ERROR_SCREEN);
    }

    public void command_Logout(View v){
        FirebaseAuth.getInstance().signOut();
        switchScreen(ALREADY_LOGGED_IN_SCREEN, LOGIN_OR_REGISTER_SCREEN);
    }
}