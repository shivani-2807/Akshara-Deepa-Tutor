package com.example.aksharadeepatutor

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.RadarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.RadarData
import com.github.mikephil.charting.data.RadarDataSet
import com.github.mikephil.charting.data.RadarEntry
import com.github.mikephil.charting.formatter.ValueFormatter

@Composable
fun StrengthChartScreen(
    scienceScore: Float,
    mathScore: Float,
    socialScore: Float
) {

    AndroidView(
        factory = { context ->

            val radarChart = RadarChart(context)

            val entries = listOf(
                RadarEntry(scienceScore),
                RadarEntry(mathScore),
                RadarEntry(socialScore)
            )

            val dataSet = RadarDataSet(
                entries,
                "Subject Strength"
            )

            val radarData = RadarData(dataSet)

            radarChart.data = radarData

            val labels = listOf(
                "Science",
                "Math",
                "Social"
            )

            radarChart.xAxis.valueFormatter =
                object : ValueFormatter() {

                    override fun getFormattedValue(value: Float): String {
                        return labels[value.toInt() % labels.size]
                    }
                }

            radarChart.xAxis.position =
                XAxis.XAxisPosition.BOTTOM

            radarChart.layoutParams =
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    900
                )

            radarChart.invalidate()

            radarChart
        }
    )
}