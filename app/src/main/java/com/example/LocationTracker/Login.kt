package com.example.LocationTracker

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.util.Patterns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Composable
fun LoginScreen(mainActivity: MainActivity, navController: NavController) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var success by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    val emailPattern = Patterns.EMAIL_ADDRESS

    val viewModel = viewModel<SignInViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleScope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
        onResult = { result ->
            if(result.resultCode == RESULT_OK) {
                lifecycleScope.launch {
                    val signInResult = mainActivity.googleAuthUiClient.signInWithIntent(
                        intent = result.data ?: return@launch
                    )
                    viewModel.onSignInResult(signInResult)
                }
            }
        }
    )

    LaunchedEffect(key1 = state.isSignInSuccessful) {
        if(state.isSignInSuccessful) {
            Toast.makeText(
                mainActivity,
                "Sign in successful",
                Toast.LENGTH_LONG
            ).show()

            CoroutineScope(Dispatchers.IO).launch {

                if(mainActivity.googleAuthUiClient.getSignedInUser()?.username != null && mainActivity.googleAuthUiClient.getSignedInUser()?.userId != null)
                success = Googlesignin(mainActivity.googleAuthUiClient.getSignedInUser()?.username!!, mainActivity.googleAuthUiClient.getSignedInUser()?.userId!!,"" )
            }
        }
    }


    if (success && !state.isSignInSuccessful) {
        navController.navigate("home")
    }

    if(success && state.isSignInSuccessful) {
        Utils.Sharedhelper.putBoolean(mainActivity,Utils.USER_LOGGED,true)
        Utils.Sharedhelper.putString(mainActivity,Utils.USER_MAIL,mainActivity.googleAuthUiClient.getSignedInUser()?.userId!!)
        navController.navigate("home")
        viewModel.resetState()
    }

    Scaffold(
        content = { paddingValues ->
        Column(Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1055C9), Color.Black, Color.Black)
                )
            ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {

            LottieAnimationView(filename = "Login.json", modifier = Modifier.size(300.dp))

            Card(
                modifier = Modifier.fillMaxHeight(),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )){

                Column(modifier = Modifier
                    .padding(20.dp)
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                    horizontalAlignment = Alignment.CenterHorizontally){
                    Text(
                        "Login",
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 30.dp),
                        color = Color.Black
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = false
                        },
                        isError = emailError,
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (emailError) Color.Red else Color.Gray,
                            unfocusedBorderColor = if (emailError) Color.Red else Color.Gray,
                            unfocusedTextColor = Color.Black,
                            focusedTextColor = Color.Black,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Black,
                        ),
                        maxLines = 1
                    )

                    if (emailError) {
                        Text(
                            "*Invalid mail format",
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = false
                        },
                        isError = passwordError,
                        label = { Text("Password") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (passwordError) Color.Red else Color.Gray,
                            unfocusedBorderColor = if (passwordError) Color.Red else Color.Gray,
                            unfocusedTextColor = Color.Black,
                            focusedTextColor = Color.Black,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Black,
                        ),
                        maxLines = 1
                    )

                    if (passwordError) {
                        Text(
                            "*Password must be at least 6 characters",
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        onClick = {

                            emailError = !emailPattern.matcher(email).matches()
                            passwordError = password.length < 6

                            if (!emailError && !passwordError) {
                                CoroutineScope(Dispatchers.IO).launch {
                                    success = loginUser(email, password)
                                    message = if (success) "" else "Invalid Credentials"

                                    if (success) {
                                        Utils.Sharedhelper.putBoolean(
                                            mainActivity,
                                            Utils.USER_LOGGED,
                                            true
                                        )
                                        Utils.Sharedhelper.putString(
                                            mainActivity,
                                            Utils.USER_MAIL,
                                            email
                                        )
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(7.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1055C9)
                        )
                    ) {
                        Text(
                            "Login",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 5.dp)
                        )
                    }

                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(50.dp),
                        onClick = {
                            if(checkForInternet(mainActivity)) {
                                lifecycleScope.launch {
                                    val signInIntentSender =
                                        mainActivity.googleAuthUiClient.signIn()
                                    launcher.launch(
                                        IntentSenderRequest.Builder(
                                            signInIntentSender ?: return@launch
                                        ).build()
                                    )
                                }
                            }
                            else {
                                Toast.makeText(mainActivity,"No Internet connection...",Toast.LENGTH_LONG).show()
                            }
                    },
                        modifier = Modifier.border(
                            shape = RoundedCornerShape(50.dp),
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF4285F4),
                                    Color(0xFFEA4335),
                                    Color(0xFFFBBC05),
                                    Color(0xFF34A853)
                                )
                            ),
                            width = 2.dp
                        )
                    )
                    {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                            ){
                            Image(
                                painter = painterResource(R.drawable.google),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(30.dp)
                                    .padding(
                                        end = 10.dp
                                    )
                            )
                            Text(
                                "Sign-in",
                                color = Color.Black,
                                fontWeight = FontWeight.Normal,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Don't have an account?",
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 7.dp)
                        )

                        TextButton(onClick = { navController.navigate("signup") }) {
                            Text(
                                "Sign Up",
                                color = Color(0xFF1055C9),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                            )
                        }
                    }

                    Text(message,
                        color = Color.Red,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier)
                }
            }
    }
    },
        containerColor = Color.White
    )
    onetimecall = true

    BackHandler {
        mainActivity.finishAffinity()
        mainActivity.finish()
    }
}


suspend fun loginUser(email: String, password: String): Boolean {
    val user = realm.query(
        User::class,
        "email == $0 AND password == $1",
        email,
        password
    ).first().find()

    return user != null
}