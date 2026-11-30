package com.example.myapplication.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.myapplication.MainActivity
import com.example.myapplication.SharedPreferencesAppPreferences
import com.example.myapplication.buildConfigWhiteLabelBrand
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleAdminPortal
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.server.loadInstitutionConfig
import com.example.myapplication.ui.InstitutionIconStore
import kotlin.math.roundToInt

/**
 * Android Home Screen Widget displaying the active role's next class, room, and key metric
 * (GWA & Tuition Balance for Students; Pending Grading & Unread Inbox for Faculty) alongside
 * the connected default institution's name.
 */
class KoAkademyWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = SharedPreferencesAppPreferences(context)
        val accountId = prefs.signedInAccount
        val account = accountId?.let { PortalDirectory.resolve(it) }
        val institution = prefs.loadInstitutionConfig(buildConfigWhiteLabelBrand())
        val logoBitmap = InstitutionIconStore.loadCachedBitmap(context, institution.iconUrl)

        provideContent {
            GlanceTheme {
                WidgetCard(
                    institutionName = institution.name,
                    logoBitmap = logoBitmap,
                    accountRole = account?.role,
                    accountName = account?.name,
                )
            }
        }
    }
}

@Composable
private fun WidgetCard(
    institutionName: String,
    logoBitmap: Bitmap?,
    accountRole: PortalRole?,
    accountName: String?,
) {
    val colors = GlanceTheme.colors
    val headerPrefix = institutionName.ifBlank { "KoAkademy" }.uppercase()
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(colors.surface)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        when (accountRole) {
            PortalRole.Student -> {
                val next = SampleStudentPortal.sessionsFor(SampleStudentPortal.today).firstOrNull()
                val gpa = SampleStudentPortal.gpaOrNull?.let { g ->
                    val scaled = (g * 100.0).roundToInt()
                    "${scaled / 100}.${(scaled % 100).toString().padStart(2, '0')}"
                } ?: "—"

                WidgetHeaderRow(
                    title = "$headerPrefix · UP NEXT (${SampleStudentPortal.today.short.uppercase()})",
                    logoBitmap = logoBitmap,
                    institutionName = institutionName,
                    primaryColor = colors.primary,
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = if (next != null) {
                        "${next.first.code} · ${next.first.title}"
                    } else {
                        "No classes today"
                    },
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                if (next != null) {
                    Text(
                        text = "${next.second.start} – ${next.second.end} · ${next.second.room}",
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.height(10.dp))
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        text = "GWA $gpa",
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    Text(
                        text = "Bal ${SampleStudentPortal.tuitionBalance}",
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }

            PortalRole.Faculty -> {
                val next = SampleFacultyPortal.sessionsFor(SampleFacultyPortal.today).firstOrNull()
                WidgetHeaderRow(
                    title = "$headerPrefix · TEACHING (${SampleFacultyPortal.today.short.uppercase()})",
                    logoBitmap = logoBitmap,
                    institutionName = institutionName,
                    primaryColor = colors.primary,
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = if (next != null) {
                        "${next.first.code} · ${next.first.title}"
                    } else {
                        "No sessions scheduled"
                    },
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                if (next != null) {
                    Text(
                        text = "${next.second.start} · ${next.second.room} · ${next.first.enrolled} students",
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.height(10.dp))
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        text = "${SampleFacultyPortal.pendingGrading} to grade",
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    Text(
                        text = "${SampleFacultyPortal.unreadMessages} unread",
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }

            PortalRole.Admin -> {
                WidgetHeaderRow(
                    title = "$headerPrefix · ADMIN COMMAND",
                    logoBitmap = logoBitmap,
                    institutionName = institutionName,
                    primaryColor = colors.primary,
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = "${SampleAdminPortal.pendingApprovalsCount} approvals pending",
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = "${SampleAdminPortal.activeStudents} students · ${SampleAdminPortal.gateCheckInsToday} gate scans today",
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(10.dp))
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        text = "${SampleAdminPortal.urgentApprovalsCount} urgent",
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    Text(
                        text = "Tap to scan ID",
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }

            null -> {
                WidgetHeaderRow(
                    title = headerPrefix,
                    logoBitmap = logoBitmap,
                    institutionName = institutionName,
                    primaryColor = colors.primary,
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = accountName ?: "Open app to sign in",
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = "View today's schedule, grades, and tuition status.",
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun WidgetHeaderRow(
    title: String,
    logoBitmap: Bitmap?,
    institutionName: String,
    primaryColor: ColorProvider,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        if (logoBitmap != null) {
            Image(
                provider = ImageProvider(logoBitmap),
                contentDescription = institutionName,
                modifier = GlanceModifier.size(18.dp).cornerRadius(5.dp),
            )
            Spacer(GlanceModifier.width(6.dp))
        }
        Text(
            text = title,
            style = TextStyle(
                color = primaryColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

class KoAkademyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KoAkademyWidget()
}
