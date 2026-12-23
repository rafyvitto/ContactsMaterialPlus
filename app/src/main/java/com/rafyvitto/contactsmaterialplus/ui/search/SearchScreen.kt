package com.rafyvitto.contactsmaterialplus.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.PhoneNumbers
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Prefill
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.ContactRow
import com.rafyvitto.contactsmaterialplus.ui.components.EmptyState
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.glassSurface

@Composable
fun SearchScreen(vm: ContactsViewModel, onBack: () -> Unit, onOpenContact: (Long) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val results = remember(query, contacts) { vm.search(query) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val phoneLike = remember(query) {
        query.isNotBlank() && query.all { it.isDigit() || it in "+*#()- ." } && query.count(Char::isDigit) >= 3
    }
    val emailLike = remember(query) { query.contains('@') && query.contains('.') }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(56.dp)
                .glassSurface(CircleShape, MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search names, numbers, emails") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focus),
                )
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, contentDescription = "Clear search") }
                }
            }
        }

        if (query.isNotBlank() && results.isEmpty() && !phoneLike && !emailLike) {
            EmptyState(icon = Icons.Outlined.SearchOff, title = "No results", message = "No contacts match \"$query\".")
            return@Column
        }

        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            if ((phoneLike || emailLike) && results.isEmpty()) {
                item(key = "create") {
                    ExpressiveSegmentedRow(
                        index = 0,
                        count = 1,
                        onClick = {
                            vm.navigate(
                                Route.Edit(
                                    prefill = if (phoneLike) Prefill(phone = PhoneNumbers.digitsOnly(query)) else Prefill(email = query.trim()),
                                ),
                            )
                        },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Create contact for \"${query.trim()}\"", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 16.dp))
                    }
                }
            }
            if (results.isNotEmpty()) {
                item(key = "header") { SectionHeader("${results.size} ${if (results.size == 1) "contact" else "contacts"}") }
            }
            itemsIndexed(results, key = { _, c -> c.id }) { i, c ->
                ContactRow(contact = c, index = i, count = results.size, onClick = { onOpenContact(c.id) })
            }
        }
    }
}
