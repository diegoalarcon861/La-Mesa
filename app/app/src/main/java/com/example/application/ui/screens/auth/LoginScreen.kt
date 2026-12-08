package com.example.application.ui.screens.auth

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.R
import com.example.application.ui.components.LightStatusBarIcons
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.AppTheme
import com.example.application.ui.theme.LoginColors
import com.example.application.ui.theme.Paleta
import com.example.application.ui.theme.Poppins

/**
 * Inicio de sesión, fiel a Figma (node 196:512, frame de 412 x 917).
 *
 * - Teléfono vertical: logo, "La Mesa" y la frase arriba; la hoja con el formulario sube desde abajo.
 * - Horizontal / pantallas anchas: dos paneles (textos a la izquierda, hoja a la derecha).
 * - Las medidas escalan con la pantalla; el formulario hace scroll si no cabe y sube con el teclado.
 *
 * Esta pantalla llega hasta los bordes (`drawsBehindStatusBar` y `drawsBehindNavigationBar` en
 * [com.example.application.ui.navigation.AppDestination.Login]); ella misma respeta esas zonas.
 */
@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onOpenSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    startVisible: Boolean = false, // true solo para el preview (sin animación de entrada)
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    // rememberSaveable: al girar la pantalla la hoja ya está arriba y no repite la animación
    var sheetVisible by rememberSaveable { mutableStateOf(startVisible) }
    LaunchedEffect(Unit) { sheetVisible = true }

    val canSubmit = email.isNotBlank() && password.isNotBlank()
    val submit = { if (canSubmit) onLogin(email.trim(), password.trim()) }

    LightStatusBarIcons()

    BoxWithConstraints(modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        val twoPane = w > h

        // Factor de escala respecto al frame de Figma (412 x 917)
        val scale = (if (twoPane) h.value / 640f else minOf(w.value / 412f, h.value / 800f))
            .coerceIn(0.78f, 1.2f)

        val enter = slideInVertically(
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            initialOffsetY = { it }
        ) + fadeIn(tween(350))

        LoginBackground()

        if (!twoPane) {
            // ---- Vertical ----
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(h * 0.41f),
                contentAlignment = Alignment.TopCenter
            ) {
                LoginHeader(scale, Modifier.statusBarsPadding().padding(top = 31.dp * scale))
            }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
            ) {
                AnimatedVisibility(visible = sheetVisible, enter = enter) {
                    LoginSheet(
                        scale = scale,
                        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                        email = email, onEmailChange = { email = it },
                        password = password, onPasswordChange = { password = it },
                        showPassword = showPassword, onTogglePassword = { showPassword = !showPassword },
                        canSubmit = canSubmit, onSubmit = submit,
                        onOpenSignUp = onOpenSignUp, onForgotPassword = onForgotPassword,
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .heightIn(min = h * 0.59f, max = h * 0.85f)
                    )
                }
            }
        } else {
            // ---- Horizontal / ancho ----
            Row(Modifier.fillMaxSize().statusBarsPadding()) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    LoginHeader(scale, Modifier.padding(horizontal = 16.dp))
                }
                Box(
                    Modifier.weight(1f).fillMaxHeight().imePadding(),
                    contentAlignment = Alignment.Center
                ) {
                    this@Row.AnimatedVisibility(visible = sheetVisible, enter = enter) {
                        LoginSheet(
                            scale = scale,
                            shape = RoundedCornerShape(40.dp),
                            email = email, onEmailChange = { email = it },
                            password = password, onPasswordChange = { password = it },
                            showPassword = showPassword, onTogglePassword = { showPassword = !showPassword },
                            canSubmit = canSubmit, onSubmit = submit,
                            onOpenSignUp = onOpenSignUp, onForgotPassword = onForgotPassword,
                            modifier = Modifier
                                .padding(16.dp)
                                .widthIn(max = 480.dp)
                                .fillMaxWidth()
                                .heightIn(max = h - 32.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Foto de fondo (drawable `salmon_horno`) oscurecida al 20 %. Se busca por nombre: si la foto aún no está en
 * res/drawable se usa un degradado oscuro de la paleta, así la app compila y se ve bien igualmente.
 */
@SuppressLint("DiscouragedApi")
@Composable
private fun LoginBackground() {
    val context = LocalContext.current
    val photo = remember {
        context.resources.getIdentifier("salmon_horno", "drawable", context.packageName)
    }
    if (photo != 0) {
        Image(
            painter = painterResource(photo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(Modifier.fillMaxSize().background(LoginColors.photoShade))
    } else {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Paleta.negroSuave, Paleta.negroBase)))
        )
    }
}

@Composable
private fun LoginHeader(scale: Float, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mismo tamaño que el frame blanco de Figma (100 x 100)
        Image(
            painter = painterResource(R.drawable.logoapp),
            contentDescription = "Logo de La Mesa",
            modifier = Modifier.size(100.dp * scale),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(30.dp * scale))
        Text(
            text = "La Mesa",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = (50f * scale).sp,
            lineHeight = (50f * scale).sp,
            letterSpacing = 0.5.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp * scale))
        Text(
            text = "Comencemos a descubrir cosas nuevas",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = (25f * scale).sp,
            lineHeight = (25f * scale).sp,
            letterSpacing = 0.25.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(max = 361.dp * scale)
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun LoginSheet(
    scale: Float,
    shape: Shape,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    canSubmit: Boolean,
    onSubmit: () -> Unit,
    onOpenSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .clip(shape)
            .background(LoginColors.sheet)
            // La hoja se extiende bajo la barra de navegación; el contenido queda por encima de ella
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 30.dp, end = 30.dp, top = 35.dp * scale, bottom = 28.dp * scale),
    ) {
        LoginField(
            label = "Correo",
            value = email,
            onValueChange = onEmailChange,
            scale = scale,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        )
        Spacer(Modifier.height(12.dp * scale))
        LoginField(
            label = "Contraseña",
            value = password,
            onValueChange = onPasswordChange,
            scale = scale,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onSubmit() }),
            trailing = {
                TextButton(onClick = onTogglePassword) {
                    Text(
                        if (showPassword) "Ocultar" else "Ver",
                        color = AppColors.primary,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        )

        // Enlace a "olvidé mi contraseña" (no está en el diseño; se conserva para no perder esa pantalla).
        // Si no lo quieres, borra este bloque y el parámetro onForgotPassword.
        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.End),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        ) {
            Text(
                "¿Olvidaste tu contraseña?",
                color = LoginColors.label,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(10.dp * scale))
        Button(
            onClick = onSubmit,
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp * scale),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.primary,
                contentColor = AppColors.onPrimary,
                disabledContainerColor = AppColors.primary.copy(alpha = 0.5f),
                disabledContentColor = AppColors.onPrimary.copy(alpha = 0.8f)
            )
        ) {
            Text(
                "Iniciar sesión",
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = (25f * scale).sp,
                letterSpacing = 0.25.sp,
                maxLines = 1
            )
        }

        Spacer(Modifier.height(30.dp * scale))
        HorizontalDivider(thickness = 1.dp, color = LoginColors.label)
        Spacer(Modifier.height(8.dp))

        // Dos textos en fila: el mensaje y el vínculo a la pantalla de registro
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "¿No tienes una cuenta?",
                color = LoginColors.label,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                letterSpacing = 0.15.sp,
                modifier = Modifier.weight(1f, fill = false)
            )
            Box(
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onOpenSignUp)
                    .heightIn(min = 48.dp)
                    .padding(start = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Registrarse",
                    color = AppColors.primary,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    letterSpacing = 0.15.sp
                )
            }
        }
    }
}

@Composable
private fun LoginField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    scale: Float,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(modifier) {
        Text(
            label,
            color = LoginColors.label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = (20f * scale).sp,
            lineHeight = (25f * scale).sp,
            letterSpacing = 0.2.sp
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp * scale)
                .semantics { contentDescription = label },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            textStyle = TextStyle(fontFamily = Poppins, fontSize = (18f * scale).sp, color = LoginColors.input),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            trailingIcon = trailing,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = LoginColors.field,
                unfocusedContainerColor = LoginColors.field,
                focusedBorderColor = AppColors.primary,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = LoginColors.input,
                unfocusedTextColor = LoginColors.input,
                cursorColor = AppColors.primary
            )
        )
    }
}

// ------------------------------------------------------------------------------------------------
// Preview (móvil vertical)
// ------------------------------------------------------------------------------------------------

@Preview(name = "Login – móvil vertical", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun LoginScreenPreview() {
    AppTheme {
        LoginScreen(
            onLogin = { _, _ -> },
            onOpenSignUp = {},
            onForgotPassword = {},
            startVisible = true,
        )
    }
}