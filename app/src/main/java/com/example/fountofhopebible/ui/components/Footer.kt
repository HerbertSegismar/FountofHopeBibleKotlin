package com.example.fountofhopebible.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Footer() {
    val uriHandler = LocalUriHandler.current
    val myBibleUrl = "https://mybible.zone/us/"
    val contactEmail = "fountofhopedevotionals@gmail.com"
    val devotionalsUrl = "https://fountofhope.org/"

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Made with ❤️ For All Believers Worldwide", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        Text("© Copyright ${java.time.Year.now().value}", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        Text("App Created By: Herbert Segismar", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Text("Contact: ", style = MaterialTheme.typography.labelSmall)
            Text(
                text = contactEmail,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                ),
                modifier = Modifier.clickable { uriHandler.openUri("mailto:$contactEmail") }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        // The SVG is best handled as a vector drawable resource in Android
        // Image(painter = painterResource(id = R.drawable.ic_christ_is_risen), contentDescription = null)
        Spacer(modifier = Modifier.height(16.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row {
                Text("Special thanks to the ", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = "MyBible",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier.clickable { uriHandler.openUri(myBibleUrl) }
                )
                Text(" team", style = MaterialTheme.typography.labelSmall)
            }
            Text("for making their modules available.", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Text("Visit our Daily Devotionals Website ", style = MaterialTheme.typography.labelSmall)
            Text(
                text = "FountOfHope.Org",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                ),
                modifier = Modifier.clickable { uriHandler.openUri(devotionalsUrl) }
            )
        }
    }
}
