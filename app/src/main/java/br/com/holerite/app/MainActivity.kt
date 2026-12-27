package br.com.holerite.app

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.widget.*
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private val fields = linkedMapOf<String, EditText>()
    private lateinit var result: TextView
    private lateinit var history: TextView
    private val prefs by lazy { getSharedPreferences("holerite_local", Context.MODE_PRIVATE) }
    private val br = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(13,71,161); window.navigationBarColor = Color.rgb(13,71,161)
        val scroll=ScrollView(this)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,18,18,28); setBackgroundColor(Color.rgb(239,245,252)) }
        scroll.addView(root); setContentView(scroll)
        root.addView(TextView(this).apply { text="CALCULADORA DE HOLERITE\nSeu salário na palma da mão"; textSize=22f; setTextColor(Color.WHITE); gravity=Gravity.CENTER; setPadding(12,22,12,22); setBackgroundColor(Color.rgb(13,71,161)) },match())
        section(root,"REFERÊNCIA E SALÁRIO")
        field(root,"Mês / ano","12/2025",false); field(root,"Salário-base (R$)","4041,18"); field(root,"Divisor mensal de horas","220")
        section(root,"VENCIMENTOS DO HOLERITE")
        listOf(
            "Horas trabalhadas — referência (horas)" to "179,50","Horas trabalhadas — valor (R$)" to "3297,24",
            "DSR — referência (horas)" to "36,67","DSR — valor (R$)" to "673,53",
            "DSR reflexos — referência" to "44","DSR reflexos — valor (R$)" to "242,47",
            "Adicional de periculosidade — referência" to "220","Adicional de periculosidade — valor (R$)" to "1212,35",
            "Horas abonadas pelo empregador — referência" to "3,83","Horas abonadas — valor (R$)" to "70,41",
            "Adicional noturno — referência (horas)" to "0","Adicional noturno — valor (R$)" to "0",
            "Insalubridade — valor (R$)" to "0","Outros vencimentos — valor (R$)" to "0"
        ).forEach { field(root,it.first,it.second) }
        section(root,"HORAS EXTRAS — DUAS LINHAS INDEPENDENTES")
        field(root,"1ª linha — quantidade de horas","0"); field(root,"1ª linha — adicional (%)","50"); field(root,"1ª linha — valor manual (R$)","0")
        field(root,"2ª linha — quantidade de horas","0"); field(root,"2ª linha — adicional (%)","100"); field(root,"2ª linha — valor manual (R$)","0")
        field(root,"DSR sobre horas extras — valor manual (R$)","0")
        section(root,"INSS E IRRF")
        field(root,"INSS — base de cálculo (R$)","5496,00"); field(root,"INSS — alíquota / faixa (%)","14"); field(root,"INSS — desconto (R$)","579,02")
        field(root,"IRRF — base de cálculo (R$)","5496,00"); field(root,"IRRF — alíquota / faixa (%)","22,5"); field(root,"IRRF — desconto (R$)","56,00")
        section(root,"DESCONTOS E BENEFÍCIOS")
        field(root,"Integralização de capital CRE (%)","3"); field(root,"Parcela empréstimo CREDCOL (R$)","207,84")
        field(root,"Plano de saúde — multiplicador","1"); field(root,"Plano de saúde — valor unitário (R$)","315,36")
        field(root,"Plano odontológico — multiplicador","1"); field(root,"Plano odontológico — valor unitário (R$)","26")
        field(root,"Desconto de refeições (R$)","46,80"); field(root,"Contribuição confederativa (R$)","13,16")
        field(root,"Coparticipação plano de saúde — multiplicador","1"); field(root,"Coparticipação plano de saúde — valor unitário (R$)","42,20")
        field(root,"Vale-transporte (R$)","0"); field(root,"Outros descontos (R$)","0")
        section(root,"BASES E ENCARGOS")
        field(root,"Base de cálculo FGTS (R$)","5496,00"); field(root,"Alíquota FGTS (%)","8"); field(root,"FGTS do mês (R$)","439,68")
        field(root,"Dias trabalhados no ciclo","5"); field(root,"Dias de folga no ciclo","2"); field(root,"Data da primeira folga (dd/mm/aaaa)","",false)
        section(root,"RESUMO DO CÁLCULO")
        result=TextView(this).apply { textSize=16f; setTextColor(Color.rgb(13,71,161)); setPadding(14,14,14,14); setBackgroundColor(Color.WHITE) }
        root.addView(result,match())
        root.addView(Button(this).apply { text="CALCULAR"; setOnClickListener { calculate() } },match())
        root.addView(Button(this).apply { text="SALVAR NO HISTÓRICO"; setOnClickListener { calculate(); saveSnapshot() } },match())
        root.addView(Button(this).apply { text="LIMPAR CAMPOS VARIÁVEIS"; setOnClickListener { clearVariableFields() } },match())
        section(root,"HISTÓRICO LOCAL")
        history=TextView(this).apply { textSize=14f; setTextColor(Color.DKGRAY); setPadding(8,8,8,8) }; root.addView(history)
        history.text=prefs.getString("history","Nenhum cálculo salvo ainda."); calculate()
    }
    private fun match()=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT)
    private fun section(root:LinearLayout,label:String) { root.addView(TextView(this).apply { text=label; textSize=16f; setTextColor(Color.rgb(13,71,161)); setPadding(4,22,4,8); setTypeface(null,android.graphics.Typeface.BOLD) }) }
    private fun field(root:LinearLayout,label:String,value:String,numeric:Boolean=true) {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(0,3,0,7) }
        box.addView(TextView(this).apply { text=label; textSize=13f; setTextColor(Color.DKGRAY) })
        val edit=EditText(this).apply { setText(value); textSize=16f; setSingleLine(true); inputType=if(numeric) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED else InputType.TYPE_CLASS_TEXT; setPadding(12,8,12,8); setBackgroundColor(Color.WHITE) }
        box.addView(edit,match()); root.addView(box,match()); fields[label]=edit
    }
    private fun raw(label:String)=fields[label]?.text?.toString()?.trim().orEmpty()
    private fun n(label:String):Double=raw(label).replace(".","").replace(",",".").toDoubleOrNull() ?: 0.0
    private fun calculate() {
        val hourly=n("Salário-base (R$)")/(n("Divisor mensal de horas").takeIf{it>0}?:220.0)
        val extra1=n("1ª linha — quantidade de horas")*hourly*(1+n("1ª linha — adicional (%)")/100)+n("1ª linha — valor manual (R$)")
        val extra2=n("2ª linha — quantidade de horas")*hourly*(1+n("2ª linha — adicional (%)")/100)+n("2ª linha — valor manual (R$)")
        val earnings=listOf("Horas trabalhadas — valor (R$)","DSR — valor (R$)","DSR reflexos — valor (R$)","Adicional de periculosidade — valor (R$)","Horas abonadas — valor (R$)","Adicional noturno — valor (R$)","Insalubridade — valor (R$)","Outros vencimentos — valor (R$)").sumOf{n(it)}+extra1+extra2+n("DSR sobre horas extras — valor manual (R$)")
        val cre=earnings*n("Integralização de capital CRE (%)")/100
        val health=n("Plano de saúde — multiplicador")*n("Plano de saúde — valor unitário (R$)")
        val dental=n("Plano odontológico — multiplicador")*n("Plano odontológico — valor unitário (R$)")
        val copay=n("Coparticipação plano de saúde — multiplicador")*n("Coparticipação plano de saúde — valor unitário (R$)")
        val deductions=listOf("INSS — desconto (R$)","IRRF — desconto (R$)","Parcela empréstimo CREDCOL (R$)","Desconto de refeições (R$)","Contribuição confederativa (R$)","Vale-transporte (R$)","Outros descontos (R$)").sumOf{n(it)}+cre+health+dental+copay
        val net=earnings-deductions
        val fgtsBase=n("Base de cálculo FGTS (R$)").takeIf{it>0}?:earnings
        val fgts=fgtsBase*n("Alíquota FGTS (%)")/100
        result.text="1ª linha de horas extras: "+br.format(extra1)+"\n2ª linha de horas extras: "+br.format(extra2)+"\n\n"+
            "TOTAL DE VENCIMENTOS: "+br.format(earnings)+"\n"+
            "INSS (base "+br.format(n("INSS — base de cálculo (R$)"))+", "+n("INSS — alíquota / faixa (%)")+"%): "+br.format(n("INSS — desconto (R$)"))+"\n"+
            "IRRF (base "+br.format(n("IRRF — base de cálculo (R$)"))+", "+n("IRRF — alíquota / faixa (%)")+"%): "+br.format(n("IRRF — desconto (R$)"))+"\n"+
            "CRE: "+br.format(cre)+"\nPlano de saúde: "+br.format(health)+"\nPlano odontológico: "+br.format(dental)+"\nCoparticipação: "+br.format(copay)+"\n"+
            "TOTAL DE DESCONTOS: "+br.format(deductions)+"\n\nSALÁRIO LÍQUIDO ESTIMADO: "+br.format(net)+"\n\n"+
            "BASE FGTS: "+br.format(fgtsBase)+"\nFGTS DO MÊS ("+n("Alíquota FGTS (%)")+"%): "+br.format(fgts)+"\n\n"+
            "Observação: INSS, IRRF, DSR e bases são editáveis e precisam ser conferidos com a tabela vigente e as regras da empresa/convenção."
    }
    private fun saveSnapshot() {
        val item=raw("Mês / ano")+": "+result.text.toString().substringAfter("SALÁRIO LÍQUIDO ESTIMADO: ").substringBefore("\n")
        val old=prefs.getString("history","").orEmpty()
        val updated=(item+if(old.isBlank()||old=="Nenhum cálculo salvo ainda.") "" else "\n"+old).lines().take(24).joinToString("\n")
        prefs.edit().putString("history",updated).apply(); history.text=updated
        Toast.makeText(this,"Cálculo salvo neste aparelho.",Toast.LENGTH_SHORT).show()
    }
    private fun clearVariableFields() {
        fields.forEach { (label,edit)-> if(label.contains("quantidade de horas")||label.contains("valor manual")||label.contains("Outros vencimentos")||label.contains("Vale-transporte")||label.contains("Outros descontos")) edit.setText("0") }
        calculate()
    }
}