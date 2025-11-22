package com.example.LocationTracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.work.WorkManager
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(mainActivity: MainActivity,
         navController: NavController,
         viewmodel: mainViewmodel = viewModel()){

    var user_mail = Utils.Sharedhelper.getString(mainActivity,Utils.USER_MAIL)

    var user_data by remember {
        mutableStateOf(User())
    }

    LaunchedEffect(true) {

        realm.query(User::class, "email = $0", user_mail).first().find()?.let {
            user_data = it
        }

        viewmodel.observeTimeEntries(user_mail?:"")

    }

    var context = LocalContext.current

    val RealmData by viewmodel.loctionList.collectAsState()

    var LocationData_list = RealmData.sortedBy { it.timestamp }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val showCustomPopup = remember { mutableStateOf(false) }

    val locationManager = getSystemService(
        mainActivity,
        LocationManager::class.java
    )

    var Gps_status by
    remember {
        mutableStateOf(
            locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        )
    }

    var location_permission_status by remember {
        mutableStateOf(
            ActivityCompat.checkSelfPermission(
                mainActivity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        mainActivity,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {

                Lifecycle.Event.ON_RESUME -> {

                    if (!Gps_status) {
                        Gps_status =
                            locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                    }

                    if (location_permission_status) {
                        location_permission_status = ActivityCompat.checkSelfPermission(
                            mainActivity,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED &&
                                ActivityCompat.checkSelfPermission(
                                    mainActivity,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) != PackageManager.PERMISSION_GRANTED
                    }
                }

                else -> {

                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {}

    LaunchedEffect(key1 = location_permission_status,key2 = Gps_status) {
        if (!location_permission_status && Gps_status) {
            startLocationWork(context,user_mail?:"")
            if(LocationData_list.isNullOrEmpty() && onetimecall){
                onetimecall = false
                val timestamp = System.currentTimeMillis()

                getCurrentLocation(context, fusedLocationClient) { lat, lon, addr ->
                    realm.writeBlocking {
                        copyToRealm(LocationData().apply {
                            Address = addr
                            latitude = lat
                            longitude = lon
                            this.timestamp = timestamp
                            usermail = user_mail?:""
                        })
                    }
                }
            }
        }

        realm.query(User::class, "email = $0", user_mail).first().find()?.let {
            user_data = it
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)),
                title = {
                        user_data?.name?.let {
                            Text(
                                "Hi..! ${user_data.name}",
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                },
                actions = {
                    IconButton(onClick = {
                        Utils.Sharedhelper.putBoolean(mainActivity,Utils.USER_LOGGED,false)
                        Utils.Sharedhelper.putString(mainActivity,Utils.USER_MAIL,"")

                        WorkManager.getInstance(context)
                            .cancelUniqueWork("LocationWork")

                        CoroutineScope(Dispatchers.IO).launch {
                            mainActivity.googleAuthUiClient.signOut()
                        }

                        navController.navigate("login")
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.logout),
                            contentDescription = "",
                            modifier = Modifier.size(35.dp),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1055C9)
                )

            )
        },
        floatingActionButton = {
            IconButton(
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color(0xFF1055C9)
                ),
                onClick = {
                    onetimecall = false
                    realm.writeBlocking {
                        val alldata = this.query(LocationData::class, "usermail == $0", user_mail).find()
                        delete(alldata)
                    }
                }
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 10.dp)
                .background(Color.White)
        ) {
            if (!Gps_status || location_permission_status) {
                Column(Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center){

                    LottieAnimationView(Modifier.size(200.dp),"travel.json")

                    Button(
                        modifier = Modifier.padding(top = 30.dp),
                        colors = ButtonDefaults.buttonColors(Color(0xFF1055C9)),
                        onClick = {
                            if(checkForInternet(mainActivity)){
                                if (location_permission_status) {
                                    showCustomPopup.value = true
                                } else {
                                    openGpsSettings(context)
                                }
                            }
                            else{
                                Toast.makeText(mainActivity,"No Internet connection...",Toast.LENGTH_LONG).show()
                            }
                        }) {
                        Text("Enable Location",
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }
                }
            }
            else {
                if(!LocationData_list.isNullOrEmpty()){
                    LazyColumn(modifier = Modifier
                        .padding(top = 15.dp)
                        .fillMaxSize()) {
                        itemsIndexed(LocationData_list.reversed()) { index, item ->
                            CardView(
                                item,
                                onClick = {
                                    if(checkForInternet(mainActivity)){
                                        global_location_list.clear()
                                        global_location_list.add(item)
                                        navController.navigate("googlemap")
                                    }
                                    else {
                                        Toast.makeText(mainActivity,"No Internet connection...",Toast.LENGTH_LONG).show()
                                    }
                                },
                                isCurrentLocation = LocationData_list.last() == item
                                )
                        }
                    }
                }
                else {
                    Column(Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {

                        LottieAnimationView(Modifier
                            .size(200.dp)
                            .padding(bottom = 20.dp), "travel.json")

                        Text("Fetching your location...",
                            color = Color.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    var closeAlert = remember {
        mutableStateOf(false)
    }

    if(closeAlert.value){
        closepopup(
            closeAlert,
            buttonOnClick = {
                WorkManager.getInstance(context)
                    .cancelUniqueWork("LocationWork")

                mainActivity.finishAffinity()
                mainActivity.finish()
            }
        )
    }

    if (showCustomPopup.value) {
            CustomPermissionDialog(onRetry = {
                showCustomPopup.value = false
                if(location_permission_status){
                    val intent = Intent().apply {
                        action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                        data =
                            Uri.fromParts("package", mainActivity.packageName, null)
                    }
                    mainActivity.startActivity(intent)
                }
                else{
                    openGpsSettings(context)
                }
            }, onCancel = {
                showCustomPopup.value = false
            })
        }

    BackHandler {
        closeAlert.value = true
    }
}


@Composable
fun CardView(item: LocationData,onClick:() -> Unit,isCurrentLocation:Boolean) {

    val date = Date(item.timestamp)
    val formatdate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    val formattime = SimpleDateFormat("hh:mm a", Locale.getDefault())

    val formattedDate = formatdate.format(date)
    val formattedTime = formattime.format(date)

    Card(
        border = BorderStroke(1.dp,Color(0xFF1055C9)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clickable(
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0046FF).copy(alpha = 0.15F))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1055C9),
                            // Color(0xFF004e92),
                            Color(0xFF000428),
                        )
                    )
                )
        ) {
            Column {
                Card(
                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if(!isCurrentLocation){
                            Icon(
                                painter = painterResource(R.drawable.clock),
                                contentDescription = "",
                                modifier = Modifier.size(17.dp),
                                tint = Color.White
                            )
                            Text(
                                text = "${formattedTime}",
                                fontSize = 15.sp,
                                color = Color.White,
                                modifier = Modifier.padding(start = 7.dp)
                            )
                        }
                        else{
                            Text(
                                text = "Current Location",
                                fontSize = 15.sp,
                                color = Color.White,
                                modifier = Modifier.padding(start = 7.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                style = SpanStyle(
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("Address: ")
                            }
                            append("${item.Address}")
                        },
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                style = SpanStyle(
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("Latitude: ")
                            }
                            append("${item.latitude}")
                        },
                        fontSize = 15.sp,
                        color = Color.White
                    )

                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                style = SpanStyle(
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("Longitude: ")
                            }
                            append("${item.longitude}")
                        },
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 10.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    style = SpanStyle(
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append("Date: ")
                                }
                                append("${formattedDate}")
                            },
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1F)
                        )

                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "",
                            tint = Color.White,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun CustomPermissionDialog(
    onRetry: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Location Permission Needed") },
        text = { Text("We need location access to continue. Please grant the permission.") },
        confirmButton = {
            Button(onClick = onRetry) {
                Text("Grant Permission")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun closepopup(
    popup: MutableState<Boolean>,
    buttonOnClick: () -> Unit
){

    BasicAlertDialog(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White),
        onDismissRequest ={
            popup.value = false
        },
        content = {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally){
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = {
                            popup.value = false
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ){
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "",
                            modifier = Modifier.size(25.dp),
                            tint = Color.Black
                        )
                    }
                }


                Image(
                    painter = painterResource(R.drawable.applogo),
                    contentDescription = "",
                    modifier = Modifier.size(300.dp)
                )

                Text(
                    text = "Are you sure you want to exit the app?",
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 35.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ){
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        onClick = {
                            popup.value = false
                        }
                    ) {
                        Text("No",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        border = BorderStroke(1.dp,Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        onClick = buttonOnClick
                    ) {
                        Text("Yes",
                            color = Color.Black,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    )
}