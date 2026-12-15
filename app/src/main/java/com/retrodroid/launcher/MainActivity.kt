package com.retrodroid.launcher


import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import com.retrodroid.launcher.ui.theme.AppList
import com.retrodroid.launcher.ui.theme.RetroDroidPager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text

data class LaunchableApp(
    val name: String, //Application's name
    val packageName: String //Android unique identifier for the application
)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RetroDroidHome(
                onAppClick = { packageName ->
                    val launchIntent =
                        packageManager.getLaunchIntentForPackage(packageName)

                    launchIntent?.let {
                        startActivity(it)
                    }
                }
            )
        }
    }

    private fun loadInstalledApps(): List<LaunchableApp> {

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        } // Asks Android to find activities that can be launched from an app drawer

        val activities =
            packageManager.queryIntentActivities(intent, 0)

        return activities
            .filter { it.activityInfo.packageName != packageName }
            .map {
                LaunchableApp(
                    name = it.loadLabel(packageManager).toString(),
                    packageName = it.activityInfo.packageName
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }
}



@Composable
//Refreshes the app list
fun rememberAppList(): List<LaunchableApp> {

    val context = LocalContext.current


    var apps by remember {
        mutableStateOf(loadLaunchableApps(context))
    }


    DisposableEffect(context) {

        val receiver = object : BroadcastReceiver() {

            override fun onReceive(
                context: Context,
                intent: Intent
            ) {
                // Retrieve the updated application list
                apps = loadLaunchableApps(context)
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )


        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    return apps
}


// Retrieves launchable applications from Android
fun loadLaunchableApps(context: Context): List<LaunchableApp> {

    val packageManager = context.packageManager

    return packageManager.getInstalledApplications(0)
        .mapNotNull { application ->

            val launchIntent =
                packageManager.getLaunchIntentForPackage(
                    application.packageName
                )

            if (launchIntent != null) {

                LaunchableApp(
                    name = packageManager
                        .getApplicationLabel(application)
                        .toString(),

                    packageName = application.packageName
                )

            } else {
                null
            }
        }
        .sortedBy { it.name.lowercase() }
}


//==========================================================================
@Composable
fun RetroDroidHome(
    onAppClick: (String) -> Unit
) {
    val apps = rememberAppList()

    RetroDroidPager(
        homePage = {
            val context = LocalContext.current

            val PackageManager = context.packageManager

            val applications = remember {
                PackageManager.getInstalledApplications(0)
                    .associateBy { it.packageName }
            }

            val builtInApps = setOf(
                "com.android.settings",
                "com.android.dialer",
                "com.google.android.apps.messaging",
                "com.google.android.gm",
                "com.google.android.apps.photos",
                "package:com.android.phone.overlay.pixel",
                "com.google.android.calculator",
                "com.google.android.calendar",
                "com.google.android.deskclock" ,
                "com.google.android.apps.nbu.files",
                "com.android.vending" ,
                "com.android.chrome",
                "org.lineageos.aperture"
            )
            val backgroundColor = Color(0xFF000000)

            val systemAppColor = Color(0xFF03A9F4)// Color for sys apps

            val customAppColors = mapOf(
                "com.spotify.music" to Color(0xFF1DB954),
                "com.google.android.apps.photos" to Color(0xC8E91E25),
                "com.google.android.youtube" to Color(0xFFFF0000),
                "org.mozilla.firefox" to Color(0xFF325FB7),
                "flar2.devcheck" to Color(0xFF4EB444),
                "com.reddit.frontpage" to Color(0xFFFF4006),
                "org.lineageos.aperture" to Color(0xFF7E299E)

            )

            val filteredApps = apps.filter { app ->
                app.packageName in builtInApps ||
                        (applications[app.packageName]?.flags?.and(
                            ApplicationInfo.FLAG_SYSTEM
                        ) == 0)
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = backgroundColor
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                ) {

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                        verticalArrangement = Arrangement.spacedBy(15.dp)
                    ) {

                        items(filteredApps) { app ->

                            // val applicationInfo = applications[app.packageName]


//                     Photos Icon detector
                            val customIcon = when (app.packageName) {
                                "com.google.android.apps.photos" -> R.drawable.photos_icon

                                "org.mozilla.firefox" -> R.drawable.firefox_icon

//                        "com.android.camera" -> R.drawable.camera_icon CHECK

                                "com.google.android.calculator" -> R.drawable.calculator_icon

                                "com.google.android.calendar" -> R.drawable.calendar_icon

                                "com.google.android.deskclock" -> R.drawable.clock

                                "com.google.android.apps.nbu.files" -> R.drawable.file_icon

                                "com.android.vending" -> R.drawable.google_play_icon

                                "com.google.android.apps.messaging" -> R.drawable.message_icon

                                "com.google.android.dialer" -> R.drawable.call_icon

                                "com.google.android.apps.recorder" -> R.drawable.recorder_icon

                                "com.android.settings" -> R.drawable.settings_icon

                                "com.android.chrome" -> R.drawable.chrome_icon

                                "com.google.android.youtube" -> R.drawable.youtube_icon

                                "com.retrodroid.launcher" -> R.drawable.ic_launcher_foreground

                                "com.reddit.frontpage" -> R.drawable.reddit_icon

                                "flar2.devcheck" -> R.drawable.devhack_icon

                                "com.alphainventor.filemanager" -> R.drawable.filemanager_icon

                                "org.lineageos.aperture" -> R.drawable.camera_icon
                                else -> null
                            }

                            val tileColor = when {

                                app.packageName in builtInApps -> systemAppColor

                                else -> customAppColors[app.packageName]
                                    ?: systemAppColor
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp)
                                    .background(tileColor)
                                    .clickable {
                                        onAppClick(app.packageName)
                                    }
                                    .padding(10.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {

                                customIcon?.let { iconResource ->

                                    Image(
                                        painter = painterResource(id = iconResource),
                                        contentDescription = "${app.name} icon",
                                        modifier = Modifier
                                            .size(110.dp)
                                            .align(Alignment.TopCenter),
                                        contentScale = ContentScale.Fit
                                    )
                                }

                                Text(
                                    text = app.name,
                                    color = Color.White,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }


        },
        appsPage = {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                    Spacer(modifier = Modifier.height(30.dp))
                    AppList(
                        apps = apps,
                        onAppClick = onAppClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }

        }
    )
}