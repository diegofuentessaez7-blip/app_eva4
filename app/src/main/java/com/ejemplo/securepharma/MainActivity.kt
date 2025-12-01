package com.ejemplo.securepharma

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var txtEstado: TextView
    private lateinit var txtTemp: TextView
    private lateinit var txtHum: TextView
    private lateinit var chart: LineChart

    private val entradasGrafico = ArrayList<Entry>()
    private var contadorTiempo = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtEstado = findViewById(R.id.txtEstado)
        txtTemp = findViewById(R.id.txtTemp)
        txtHum = findViewById(R.id.txtHum)
        chart = findViewById(R.id.graficoTemperatura)

        configurarGrafico()

        lifecycleScope.launch {
            txtEstado.text = "Conectando..."
            txtEstado.setTextColor(Color.GRAY)

            val hayConexion = withContext(Dispatchers.IO) {
                MongoConnection.probarConexion()
            }

            if (hayConexion) {
                txtEstado.text = "ONLINE: AWS Cloud"
                txtEstado.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                txtEstado.text = "OFFLINE: Contingencia Local"
                txtEstado.setTextColor(Color.parseColor("#E65100"))
                iniciarSimulacion()
            }
        }
    }

    private fun configurarGrafico() {
        val desc = Description()
        desc.text = ""
        chart.description = desc
        chart.setTouchEnabled(false)
        chart.setDrawGridBackground(true)
        chart.setGridBackgroundColor(Color.parseColor("#FAFAFA"))

        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.setDrawGridLines(false)
        chart.axisRight.isEnabled = false
        chart.axisLeft.axisMaximum = 12f
        chart.axisLeft.axisMinimum = 0f
        chart.legend.isEnabled = false
    }

    private fun iniciarSimulacion() {
        lifecycleScope.launch {
            while (true) {
                var temp = Random.nextDouble(3.0, 6.0)
                if (Random.nextDouble() > 0.9) temp += 4.0

                val hum = Random.nextInt(35, 50)

                txtTemp.text = String.format("%.1f", temp)
                txtHum.text = "$hum"

                if (temp > 8.0) {
                    txtTemp.setTextColor(Color.RED)
                } else {
                    txtTemp.setTextColor(Color.parseColor("#0277BD"))
                }

                agregarDatoAlGrafico(temp.toFloat())

                delay(1500)
            }
        }
    }

    private fun agregarDatoAlGrafico(valor: Float) {
        entradasGrafico.add(Entry(contadorTiempo, valor))
        contadorTiempo += 1f

        if (entradasGrafico.size > 30) entradasGrafico.removeAt(0)

        val dataSet = LineDataSet(entradasGrafico, "Temp")
        dataSet.color = Color.parseColor("#0277BD")
        dataSet.lineWidth = 3f
        dataSet.setDrawCircles(false)
        dataSet.setDrawValues(false)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#0277BD")
        dataSet.fillAlpha = 30

        val lineData = LineData(dataSet)
        chart.data = lineData
        chart.notifyDataSetChanged()
        chart.invalidate()
    }
}