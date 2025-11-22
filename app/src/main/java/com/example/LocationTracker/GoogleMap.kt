package com.example.LocationTracker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


var global_location_list = mutableListOf<LocationData>()


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleMap(mainActivity: MainActivity,navController: NavController) {

    var loader by remember {
        mutableStateOf(true)
    }

    var refresh by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(key1 = refresh){

        delay(4000)
        loader = false

    }

    var usermail = Utils.Sharedhelper.getString(mainActivity,Utils.USER_MAIL)

    val locationList = remember { mutableStateListOf<LatLng>() }

    var zoomlat by remember {
        mutableStateOf(LatLng(10.0, 76.9))
    }

    global_location_list.map {
        locationList.add(LatLng(it.latitude, it.longitude))
    }
    zoomlat = try {
        locationList.first()
    }
    catch (e: Exception){
        LatLng(10.0, 76.9)
    }



    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(zoomlat, 14f)
    }

    val properties by remember {
        mutableStateOf(MapProperties(mapType = MapType.TERRAIN))
    }

    var makerclick by remember { mutableStateOf(-1) }

    var makerdetails by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
        CenterAlignedTopAppBar(
            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)),
            title = {
                Text("Map",
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = "",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable {
                            navController.popBackStack()
                        },
                    tint = Color.White
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF1055C9)
            )
        )
    }){ paddingValues ->
        Box(Modifier
            .fillMaxSize()
            .padding(paddingValues)) {


            key(refresh) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    properties = properties,
                    cameraPositionState = cameraPositionState
                ) {

                    locationList.forEachIndexed { index, item ->
                        Marker(
                            state = MarkerState(position = LatLng(item.latitude, item.longitude)),
                            title = "${locationList.indexOfFirst { it.latitude == item.latitude && it.longitude == item.longitude }}",
                            snippet = "Lat: ${item.latitude}, Lon: ${item.longitude}",
                            onClick = { thisindex ->
                                println("Marker clicked index = $index--${thisindex.title?.toInt()}")
                                if (thisindex.title != null && thisindex.title!!.isDigitsOnly()) {
                                    var index = thisindex.title!!.toInt()
                                    makerclick = index ?: 0
                                    makerdetails = true
                                }
                                false
                            }
                        )
                    }
                }
            }

                Button(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 30.dp),
                    colors = ButtonDefaults.buttonColors(Color(0xFF1055C9)),
                    onClick = {
                        val playbackData = realm.query(
                            LocationData::class,
                            "usermail == $0",
                            usermail
                        ).find()

                        locationList.clear()
                        global_location_list.clear()
                        global_location_list.addAll(playbackData)
                        playbackData.map {
                            locationList.add(LatLng(it.latitude, it.longitude))
                        }

                        refresh = !refresh
                        loader = true
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "Playback",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }


            AnimatedVisibility(
                visible = makerdetails && makerclick >= 0 && makerclick < global_location_list.size,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInHorizontally() + fadeIn()
            ) {

                val calendar = Calendar.getInstance()

                var clciked_Data = global_location_list[makerclick]

                calendar.timeInMillis = clciked_Data.timestamp
                val monthFormatter = SimpleDateFormat("MMMM", Locale.getDefault())
                val DateFormatter = SimpleDateFormat("dd", Locale.getDefault())
                val yearFormatter = SimpleDateFormat("YYYY", Locale.getDefault())
                val monthName = monthFormatter.format(calendar.time)
                val Date = DateFormatter.format(calendar.time)
                val year = yearFormatter.format(calendar.time)


                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally){
                    IconButton(onClick = {
                        makerdetails = false
                    },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.3F)
                        )) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "",
                            tint = Color.White,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .padding(horizontal = 10.dp)
                            ,
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Row() {
                            Card(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.3F)
                                    .clip(RoundedCornerShape(10.dp)),
                                colors = CardDefaults.cardColors(Color(0xFFFF6E6E))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        Date,
                                        modifier = Modifier.padding(
                                            horizontal = 5.dp,
                                            vertical = 5.dp
                                        ),
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        monthName,
                                        modifier = Modifier.padding(
                                            horizontal = 5.dp,
                                            vertical = 5.dp
                                        ),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        year,
                                        modifier = Modifier.padding(
                                            horizontal = 5.dp,
                                            vertical = 5.dp
                                        ),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .padding(10.dp)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(
                                    text = "Address: ${clciked_Data.Address}",
                                    modifier = Modifier,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.Black,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Latitude: ${clciked_Data.latitude}",
                                    modifier = Modifier,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.Black,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Longitude: ${clciked_Data.longitude}",
                                    modifier = Modifier,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.Black,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (loader) {
                animationspec()
            }
        }
    }
}


@Composable
fun animationspec(){

    var targetSize by remember { mutableStateOf(0) }

    val animatedSize by animateIntAsState(
        targetValue = targetSize,
        label = "",
        animationSpec = tween(
            durationMillis = 4000
        )
    )

    LaunchedEffect(true) {
        targetSize = 200
    }

    val tran  = rememberInfiniteTransition()

    val color by tran.animateColor(
        initialValue = Color(0xFFEA4335),
        targetValue = Color(0xFF4285F4),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                Color(0xFF4285F4) at 1000
                Color(0xFFEA4335) at 2000
                Color(0xFFFBBC05) at 3000
                Color(0xFF34A853) at 4000
            },
            repeatMode = RepeatMode.Restart
        )
    )


    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally){

        AnimatedVisibility(visible = targetSize > 20,
            enter = slideInHorizontally(
                initialOffsetX = { -it }
            ) + fadeIn(),
        ){
            Icon(
                Icons.Default.LocationOn,
                contentDescription = "",
                tint = color,
                modifier = Modifier.size(if (animatedSize < 100) 100.dp else animatedSize.dp)
            )
        }

        AnimatedVisibility(visible = targetSize > 20,
            enter = slideInHorizontally(
                initialOffsetX = { it }
            ) + fadeIn(),
        ) {
            Spacer(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .height(if (animatedSize < 100) 10.dp else animatedSize.dp / 10)
                    .width(if (animatedSize < 100) 100.dp else animatedSize.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(color)
            )
        }
    }
}
