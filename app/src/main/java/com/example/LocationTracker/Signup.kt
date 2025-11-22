package com.example.LocationTracker

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import io.realm.kotlin.UpdatePolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(mainActivity: MainActivity,navController: NavController) {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var success by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }


    var nameError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    val emailPattern = Patterns.EMAIL_ADDRESS

    Scaffold(
        topBar = {
        },
        content = { paddingValues ->
            Column(Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1055C9), Color.Black)
                    )
                ),
                horizontalAlignment = Alignment.CenterHorizontally) {

                Box(modifier = Modifier.fillMaxWidth()){
                    IconButton(
                        modifier = Modifier
                            .padding(top = 40.dp)
                            .align(Alignment.TopStart),
                        onClick = {
                            navController.popBackStack()
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.2F)
                        )
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowLeft,
                            contentDescription = "",
                            modifier = Modifier
                                .size(30.dp),
                            tint = Color.White
                        )
                    }

                    LottieAnimationView(filename = "signin.json", modifier = Modifier.align(
                        Alignment.Center)
                        .size(270.dp).padding(top = 50.dp))
                }
                Card(
                    modifier = Modifier.fillMaxHeight(),
                    shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                            .imePadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            "Create Account",
                            fontSize = 30.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 30.dp)
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                nameError = false
                            },
                            isError = nameError,
                            label = { Text("Name") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (nameError) Color.Red else Color.Gray,
                                unfocusedBorderColor = if (nameError) Color.Red else Color.Gray,
                                unfocusedTextColor = Color.Black,
                                focusedTextColor = Color.Black,
                                focusedLabelColor = Color.Black,
                                unfocusedLabelColor = Color.Black,
                            ),
                            maxLines = 1
                        )

                        if (nameError) {
                            Text(
                                "*Invalid name",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = false
                            },
                            isError = emailError,
                            label = { Text("Email") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 15.dp),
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
                                .padding(top = 16.dp),
                            onClick = {
                                nameError = name.isBlank() || name.length < 3
                                emailError = !emailPattern.matcher(email).matches()
                                passwordError = password.isBlank() || password.length < 6

                                if (!nameError && !emailError && !passwordError) {
                                    CoroutineScope(Dispatchers.IO).launch {

                                        success = signupUser(name, email, password)

                                        message = if (!success) "Email already exists!" else ""

                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1055C9)
                            )
                        ) {
                            Text(
                                "Sign Up",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }

                        TextButton(onClick = {
                            navController.navigate("login")
                        }) {
                            Text(
                                "Already have an account?",
                                color = Color(0xFF1055C9),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier
                            )
                        }

                        Text(
                            message,
                            color = Color.Red,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier)

                    }
                }
            }
        },
        containerColor = Color.White)

    if(success) {

        Utils.Sharedhelper.putBoolean(mainActivity,Utils.USER_LOGGED,true)
        Utils.Sharedhelper.putString(mainActivity,Utils.USER_MAIL,email)

        navController.navigate("home")
    }

}


suspend fun signupUser(name: String, email: String, password: String): Boolean {
    val userExists = realm.query(User::class, "email == $0", email).first().find()
    if (userExists != null) {
        return false
    }
    else {
        realm.write {
            val user = User().apply {
                this.name = name
                this.email = email
                this.password = password
            }
            copyToRealm(user)
        }
        return true
    }
}

suspend fun Googlesignin(name: String, email: String, password: String): Boolean {
    realm.write {
            copyToRealm(User().apply {
                this.name = name
                this.email = email
                this.password = password
            },
                updatePolicy = UpdatePolicy.ALL)
    }
    return true

}
