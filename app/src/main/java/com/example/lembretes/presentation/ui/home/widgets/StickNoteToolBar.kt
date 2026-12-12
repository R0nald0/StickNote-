package com.example.lembretes.presentation.ui.home.widgets

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.canopas.lib.showcase.IntroShowcaseScope
import com.canopas.lib.showcase.component.ShowcaseStyle
import com.example.lembretes.R
import com.example.lembretes.domain.model.User
import com.example.lembretes.presentation.ui.theme.LembretesTheme
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntroShowcaseScope.StickNoteToolBar(
    modifier: Modifier,
    user: User,
    numberOfStickNotes: Int = 0,
    onOpenProfile: () -> Unit,
    openSearch: () -> Unit,
) {
    var isClosed by rememberSaveable { mutableStateOf(false) }

    val heightAnimate by animateDpAsState(targetValue = if (isClosed) 77.dp else 170.dp)
    val colorScheme = MaterialTheme.colorScheme

    val isSingular = numberOfStickNotes <= 1
    val agendadosText = if (isSingular) "lembrete agendado" else "lembretes agendados"
    val have = if (isSingular) "tem" else "têm"
    val userName = if (user.name.isEmpty())"" else " ${user.name.capitalize(Locale.current)}"

    Column(
        modifier = Modifier
            .background(
                color = colorScheme.primary,
                shape = RoundedCornerShape(bottomEnd = 30.dp, bottomStart = 30.dp)
            )
            .height(heightAnimate)
            .fillMaxWidth()
            .padding(16.dp)
            .clickable {
                isClosed = !isClosed
            }

    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = modifier.weight(0.5f),
                text = stringResource(R.string.lembrete),
                style = MaterialTheme
                    .typography.titleLarge
                    .copy(color = colorScheme.onPrimaryContainer),
            )

            IconButton(
                modifier = Modifier.introShowCaseTarget(
                    index = 1,
                    style = ShowcaseStyle.Default.copy(
                        backgroundColor = Color(0xFF7C99AC),
                        backgroundAlpha = 0.98f,
                        targetCircleColor = Color.White,
                        ),
                    content = {
                        Column {
                            Text(
                                text = stringResource(R.string.aqui_voc_pode_buscar_os_lembretes_por_t_tulo_ou_tag),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = colorScheme.onPrimary,
                                    fontWeight = FontWeight.W600
                                )
                            )
                        }
                    }
                ),
                onClick = openSearch) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "User avatar",
                    tint = colorScheme.onPrimaryContainer
                )
            }

            AsyncImage(
                modifier = modifier
                    .introShowCaseTarget(
                        index = 0,
                        style = ShowcaseStyle.Default.copy(
                            backgroundColor = Color(0xFF7C99AC),
                            backgroundAlpha = 0.98f,
                            targetCircleColor = Color.White
                        ),
                        content = {
                            Column {
                                Text(
                                    stringResource(R.string.personalize_seu_perfil),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = colorScheme.onPrimary,
                                        fontWeight = FontWeight.W500
                                    )
                                )
                                Text(
                                    stringResource(R.string.clique_para_adicionar_ou_atualizar_a_sua_imagem_e_nome),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = colorScheme.onPrimary,
                                        fontWeight = FontWeight.W600
                                    )
                                )
                            }
                        }

                    )
                    .size(width = 42.dp, height = 42.dp)
                    .clip(CircleShape)
                    .background(color = Color.Gray)
                    .border(
                        border = BorderStroke(
                            color = colorScheme.onPrimaryContainer, width = 2.dp
                        ), shape = CircleShape
                    )
                    .clickable { onOpenProfile() },
                contentScale = ContentScale.Crop,
                alpha = 0.7f,
                contentDescription = "imagem usuário",
                error = painterResource(R.drawable.ic_person_24),
                model = user.photoProfile.toUri()
            )
        }
        Spacer(modifier.height(15.dp))

        Text(
            text = "Olá${userName.take(15)}, ${daySection()}!!",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            maxLines = 1,

        )

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Você $have",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = colorScheme.onPrimaryContainer
                ),
                fontSize = 13.sp,
            )
            Text(
                text = " $numberOfStickNotes ",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer
                )
            )
            Text(
                text = agendadosText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 13.sp,
                    color = colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun SticnkNoteToolBarPreview() {
    LembretesTheme {
        /* StickNoteToolBar(
              onOpenProfile = { },
              user = User(1, "Test", ""),
              openSearch = {},
              modifier = Modifier,
              numberOfStickNotes = 3
          )*/
    }
}

private fun daySection(): String {
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 0..5 -> "Boa noite"
        in 6..11 -> "Bom Dia"
        in 12..17 -> "Boa Tarde"
        in 18..24 -> "Boa noite"
        else -> ""
    }
}

