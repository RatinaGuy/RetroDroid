
package com.retrodroid.launcher.ui.theme


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retrodroid.launcher.LaunchableApp //IMPORTANT

@Composable
fun AppList(
    apps: List<LaunchableApp>,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredApps = remember(apps, searchQuery) {
        apps.filter { app ->
            app.name.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(Color.Black)
    ) {

        RetroDroidSearchBar(
            query = searchQuery,
            onQueryChange = {searchQuery = it}
        )

        Spacer(modifier = Modifier.height(35.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(
                items = filteredApps,
                key = { it.packageName }
            ) { app ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clickable {
                            onAppClick(app.packageName)
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = app.name,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }
            }

            if (filteredApps.isEmpty()) {
                item {
                    Text(
                        text = "No applications found",
                        color = Color.Gray,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

