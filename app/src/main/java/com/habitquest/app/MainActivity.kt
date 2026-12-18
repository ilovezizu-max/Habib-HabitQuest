package com.habitquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private val bg=Color(0xFF0B1020); private val card=Color(0xFF151D32); private val accent=Color(0xFF9B7BFF); private val mint=Color(0xFF4DE2B1)
data class Habit(val id:Long,val name:String,val done:Set<String> = emptySet())
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val p=getSharedPreferences("habits",MODE_PRIVATE);setContent{MaterialTheme(colorScheme=darkColorScheme(background=bg,surface=card,primary=accent)){App(p)}}}}
@Composable fun App(p:android.content.SharedPreferences){val today=LocalDate.now().toString();val habits= remember{mutableStateListOf<Habit>().apply{val raw=p.getString("items","");if(raw.isNullOrBlank())addAll(listOf(Habit(1,"مطالعه"),Habit(2,"ورزش"),Habit(3,"یادگیری زبان"),Habit(4,"آب کافی")))else raw.lines().forEach{r->val a=r.split("|");if(a.size==3)add(Habit(a[0].toLong(),a[1],a[2].split(",").filter{it.isNotBlank()}.toSet()))}}};fun save(){p.edit().putString("items",habits.joinToString("\n"){"${it.id}|${it.name}|${it.done.joinToString(",")}"}).apply()};var name by remember{mutableStateOf("")};var adding by remember{mutableStateOf(false)};val done=habits.count{today in it.done};val xp=habits.sumOf{it.done.size}*25;Scaffold(containerColor=bg,floatingActionButton={FloatingActionButton(onClick={adding=true},containerColor=accent){Text("+")}}){pad->LazyColumn(Modifier.fillMaxSize().padding(pad).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Text("HABIT QUEST",color=accent,fontWeight=FontWeight.Bold,letterSpacing=3.sp);Text("پیشرفت امروز",fontSize=28.sp,color=Color.White,fontWeight=FontWeight.ExtraBold)};item{Column(Modifier.fillMaxWidth().background(card,RoundedCornerShape(18.dp)).padding(16.dp)){Text("${if(habits.isEmpty())0 else done*100/habits.size}٪ تکمیل",fontSize=30.sp,color=mint,fontWeight=FontWeight.Bold);Text("$done از ${habits.size} عادت • $xp XP",color=Color.White);LinearProgressIndicator(progress={if(habits.isEmpty())0f else done.toFloat()/habits.size},modifier=Modifier.fillMaxWidth(),color=mint)}};items(habits){h->Row(Modifier.fillMaxWidth().background(card,RoundedCornerShape(14.dp)).padding(12.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(h.name,color=Color.White,fontSize=17.sp);Checkbox(today in h.done,{v->val i=habits.indexOfFirst{it.id==h.id};habits[i]=h.copy(done=if(v)h.done+today else h.done-today);save()})}};item{Text("داده‌ها فقط روی همین گوشی ذخیره می‌شوند.",color=Color.LightGray,fontSize=12.sp)}}};if(adding)AlertDialog(onDismissRequest={adding=false},title={Text("عادت جدید")},text={OutlinedTextField(value=name,onValueChange={name=it},label={Text("نام عادت")})},confirmButton={TextButton(onClick={if(name.isNotBlank()){habits.add(Habit(System.currentTimeMillis(),name));save();name="";adding=false}}){Text("افزودن")}},dismissButton={TextButton(onClick={adding=false}){Text("لغو")}})}
