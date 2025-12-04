package com.mmg.dependencyframework.presentation.ui

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmg.dependencyframework.presentation.UIState
import com.mmg.dependencyframework.presentation.viewmodel.PostInfoViewModel
import com.mmg.dependencyframework.ui.theme.DependencyFrameworkTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PostInfoViewModel by viewModel()

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DependencyFrameworkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    PostScreen(
                      viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun PostScreen(viewModel: PostInfoViewModel) {
    val postState by viewModel.postInfo.collectAsState(initial = UIState.Loading)

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Button(
            onClick = { viewModel.getPostInformation() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fetch Posts")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (postState) {
            is UIState.Loading -> {
                Text("Loading...", style = MaterialTheme.typography.bodyLarge)
            }
            is UIState.Error -> {
                Text("Error: ${(postState as UIState.Error).message}", color = MaterialTheme.colorScheme.error)
            }
            is UIState.Success -> {
                val posts = (postState as UIState.Success).data
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(posts.size) { post ->
                        val p = posts[post]
                        Column(modifier = Modifier.padding(vertical = 8.dp)) {
                            Text("ID: ${p.id}", style = MaterialTheme.typography.titleSmall)
                            Text("Title: ${p.title}", style = MaterialTheme.typography.bodyLarge)
                            Text("Body: ${p.body}", style = MaterialTheme.typography.bodyMedium)
                            Divider(modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }
        }
    }
}