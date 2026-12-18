package com.habitquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val bg=Color(0xFF090E1C)
private val surface=Color(0xFF151E32)
private val surface2=Color(0xFF202B45)
private val purple=Color(0xFF9B7BFF)
private val mint=Color(0xFF4DE2B1)
private val gold=Color(0xFFFFC66D)
private val muted=Color(0xFF9AA8C7)
private val ink=Color(0xFFF4F6FF)

data class Habit(val id:Long,val name:String,val emoji:String,val done:Set<String> = emptySet(),val claimed:Set<String> = emptySet())

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val prefs=getSharedPreferences("habit_quest_data",MODE_PRIVATE)
  setContent { MaterialTheme(colorScheme=darkColorScheme(primary=purple,secondary=mint,background=bg,surface=surface,onBackground=ink,onSurface=ink)){ HabitQuest(prefs) } }
 }
}

@Composable
fun HabitQuest(p:android.content.SharedPreferences){
 val today=LocalDate.now()
 val todayKey=today.toString()
 val habits= remember {
  mutableStateListOf<Habit>().apply {
   val raw=p.getString("habits_v2","")
   if(raw.isNullOrBlank()) addAll(listOf(Habit(1,"مطالعه","📚"),Habit(2,"ورزش","💪"),Habit(3,"یادگیری زبان","🌍"),Habit(4,"آب کافی","💧")))
   else raw.lines().filter{it.isNotBlank()}.forEach { line ->
    val a=line.split("|")
    if(a.size>=3) {
     val done=if(a.size>3)a[3].split(",").filter{it.isNotBlank()}.toSet() else emptySet()
     val claimed=if(a.size>4)a[4].split(",").filter{it.isNotBlank()}.toSet() else done
     habitsAdd(this,Habit(a[0].toLongOrNull()?:System.currentTimeMillis(),a[1],a[2],done,claimed))
    }
   }
  }
 }
 fun save(){p.edit().putString("habits_v2",habits.joinToString("\n"){h->"${h.id}|${h.name.replace("|"," ").replace("\n"," ")}|${h.emoji}|${h.done.joinToString(",")}|${h.claimed.joinToString(",")}"}).apply()}
 var tab by remember{mutableIntStateOf(0)}
 var showAdd by remember{mutableStateOf(false)}
 var newName by remember{mutableStateOf("")}
 var newEmoji by remember{mutableStateOf("⚡")}
 var coins by remember{mutableIntStateOf(p.getInt("coins",0))}
 var toast by remember{mutableStateOf("")}
 val completed=habits.count{todayKey in it.done}
 val totalDone=habits.sumOf{it.done.size}
 val xp=totalDone*25
 val level=xp/250+1
 val progress=(xp%250)/250f
 val percent=if(habits.isEmpty())0 else completed*100/habits.size
 val allDates=habits.flatMap{it.done}.toSet()
 fun streak():Int { var n=0;var d=today;while(allDates.contains(d.toString())){n++;d=d.minusDays(1)};return n }
 val currentStreak=streak()
 Scaffold(containerColor=bg,bottomBar={
  NavigationBar(containerColor=surface,contentColor=ink){
   val labels=listOf("خانه","عادت‌ها","چالش‌ها","آمار","جایزه")
   val emojis=listOf("⌂","✓","🏆","▥","🎁")
   labels.forEachIndexed{i,label->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Text(emojis[i],fontSize=19.sp)},label={Text(label,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=mint,selectedTextColor=mint,indicatorColor=surface2,unselectedTextColor=muted))}
  }
 },floatingActionButton={if(tab==1)FloatingActionButton(onClick={showAdd=true},containerColor=purple,contentColor=Color.White){Text("+",fontSize=26.sp)}}
 ){padding->
  when(tab){
   0->LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=17.dp),verticalArrangement=Arrangement.spacedBy(13.dp),contentPadding=PaddingValues(top=18.dp,bottom=20.dp)){
    item{Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column{Text("HABIT QUEST",color=purple,fontWeight=FontWeight.Black,letterSpacing=3.sp,fontSize=12.sp);Text("سلام، قهرمان! 👋",color=ink,fontSize=26.sp,fontWeight=FontWeight.ExtraBold);Text(today.dayOfMonth.toString()+" / "+today.monthValue+" / "+today.year,color=muted,fontSize=12.sp)};Box(Modifier.size(48.dp).background(surface2,CircleShape),contentAlignment=Alignment.Center){Text("👑",fontSize=25.sp)}}}
    item{CardPanel{Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column{Text("پیشرفت امروز",color=muted,fontSize=13.sp);Text("$percent٪",color=mint,fontSize=38.sp,fontWeight=FontWeight.Black);Text("$completed از ${habits.size} عادت انجام شد",color=ink,fontSize=12.sp)};Column(horizontalAlignment=Alignment.End){Text("LEVEL $level",color=gold,fontWeight=FontWeight.Bold);Text("$xp XP",color=ink,fontSize=18.sp,fontWeight=FontWeight.Bold);Text("تا سطح بعدی",color=muted,fontSize=10.sp)}};LinearProgressIndicator(progress={percent/100f},modifier=Modifier.fillMaxWidth().height(9.dp),color=mint,trackColor=surface2);Text("${(250-(xp%250))} امتیاز تا ارتقای سطح بعدی",color=muted,fontSize=10.sp)}}
    item{Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){StatTile("🔥","$currentStreak","روز متوالی",Modifier.weight(1f));StatTile("⚡","$xp","امتیاز کل",Modifier.weight(1f));StatTile("🪙","$coins","سکه‌ها",Modifier.weight(1f))}}
    item{SectionTitle("برنامه امروز","TODAY'S QUEST")}
    items(habits.take(4),key={it.id}){h->HabitRow(h,todayKey,{checked->
      val i=habits.indexOfFirst{it.id==h.id};if(i>=0){val old=habits[i];val first=checked && todayKey !in old.claimed;habits[i]=old.copy(done=if(checked)old.done+todayKey else old.done-todayKey,claimed=if(first)old.claimed+todayKey else old.claimed);if(first){coins+=5;p.edit().putInt("coins",coins).apply()};save()}
    },{})}
    item{if(habits.size>4)TextButton(onClick={tab=1}){Text("نمایش همه عادت‌ها ←",color=purple)}}
    item{CardPanel{Text("🎯 مأموریت روزانه",color=gold,fontWeight=FontWeight.Bold);Text(if(completed>0)"عالیه! مأموریت امروز رو شروع کردی." else "حداقل یک عادت را کامل کن و ۲۵ سکه جایزه بگیر.",color=ink,fontSize=13.sp);Button(onClick={tab=2},colors=ButtonDefaults.buttonColors(containerColor=purple)){Text("رفتن به چالش‌ها")}}}
   }
   1->LazyColumn(Modifier.fillMaxSize().padding(padding).padding(17.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=24.dp)){
    item{SectionTitle("عادت‌های من","MY HABITS");Text("برای ثبت انجام هر عادت، تیک کن. با دکمه حذف می‌توانی موارد را پاک کنی.",color=muted,fontSize=12.sp)}
    item{CardPanel{Text("امروز: $completed / ${habits.size}",color=mint,fontWeight=FontWeight.Bold);LinearProgressIndicator(progress={if(habits.isEmpty())0f else completed.toFloat()/habits.size},modifier=Modifier.fillMaxWidth(),color=mint,trackColor=surface2)}}
    items(habits,key={it.id}){h->HabitRow(h,todayKey,{checked->
     val i=habits.indexOfFirst{it.id==h.id};if(i>=0){val old=habits[i];val first=checked&&todayKey !in old.claimed;habits[i]=old.copy(done=if(checked)old.done+todayKey else old.done-todayKey,claimed=if(first)old.claimed+todayKey else old.claimed);if(first){coins+=5;p.edit().putInt("coins",coins).apply()};save()}
    },{habits.removeAll{it.id==h.id};save()})}
    item{Button(onClick={showAdd=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=purple)){Text("+ افزودن عادت جدید")}}
   }
   2->LazyColumn(Modifier.fillMaxSize().padding(padding).padding(17.dp),verticalArrangement=Arrangement.spacedBy(13.dp),contentPadding=PaddingValues(bottom=24.dp)){
    item{SectionTitle("چالش‌ها و مأموریت‌ها","LEVEL UP YOUR LIFE")}
    item{CardPanel{Text("🎁 جایزه مأموریت روزانه",fontSize=18.sp,fontWeight=FontWeight.Bold,color=gold);Text("حداقل یک عادت را در امروز کامل کن.",color=muted,fontSize=12.sp);val key="daily_${todayKey}";val claimedDaily=p.getBoolean(key,false);Button(enabled=completed>0&&!claimedDaily,onClick={coins+=25;p.edit().putInt("coins",coins).putBoolean(key,true).apply();toast="۲۵ سکه به دست آوردی!"},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=purple)){Text(if(claimedDaily)"جایزه امروز دریافت شد ✓" else "دریافت ۲۵ سکه")}}}
    ChallengeCard("☀️","چالش روزانه","حداقل ۱ عادت در روز",if(completed>0)1 else 0,1,"هر روز")
    val weekCount=(0..6).count{d->val date=today.minusDays(d.toLong()).toString();habits.any{date in it.done}}
    ChallengeCard("📅","چالش هفتگی","در ۵ روز متفاوت از هفته عادت انجام بده",weekCount,5,"این هفته")
    val monthCount=(1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false} + (1..today.length).count{false}
    val monthDays=(1..today.length).count{false}
    val activeMonth=(1..today.dayOfMonth).count{d->habits.any{LocalDate.of(today.year,today.month,d).toString() in it.done}}
    ChallengeCard("🏆","چالش ماهانه","در ۲۰ روز از ماه فعال باش",activeMonth,20,"این ماه")
    val activeYear=(1..today.dayOfYear).count{d->habits.any{today.withDayOfYear(d).toString() in it.done}}
    ChallengeCard("🚀","چالش سالانه","در ۲۰۰ روز از سال فعال باش",activeYear,200,"امسال")
    item{Text("با تکمیل چالش‌ها، استمرار خودت را در صفحه آمار دنبال کن.",color=muted,fontSize=11.sp)}
   }
   3->LazyColumn(Modifier.fillMaxSize().padding(padding).padding(17.dp),verticalArrangement=Arrangement.spacedBy(13.dp),contentPadding=PaddingValues(bottom=24.dp)){
    item{SectionTitle("آمار و تحلیل","YOUR PERFORMANCE")}
    item{Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){StatTile("⚡","$xp","XP کل",Modifier.weight(1f));StatTile("👑","$level","سطح",Modifier.weight(1f));StatTile("🔥","$currentStreak","استریک",Modifier.weight(1f))}}
    item{CardPanel{Text("فعالیت ۷ روز اخیر",color=ink,fontWeight=FontWeight.Bold,fontSize=16.sp);val values=(6 downTo 0).map{d->val key=today.minusDays(d.toLong()).toString();habits.count{key in it.done}};BarChart(values);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){listOf("۶روز","۵روز","۴روز","۳روز","۲روز","دیروز","امروز").forEach{Text(it,color=muted,fontSize=9.sp)}}}}
    item{CardPanel{Text("نقشه فعالیت ۳۰ روز اخیر",color=ink,fontWeight=FontWeight.Bold,fontSize=16.sp);val values=(29 downTo 0).map{d->val key=today.minusDays(d.toLong()).toString();habits.count{key in it.done}};Column(verticalArrangement=Arrangement.spacedBy(5.dp)){values.chunked(10).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){row.forEach{v->Box(Modifier.weight(1f).height(25.dp).background(if(v==0)surface2 else mint.copy(alpha=(.25f+.75f*v.toFloat()/habits.size.coerceAtLeast(1)).coerceAtMost(1f)),RoundedCornerShape(5.dp)))}}}};Text("هر خانه یک روز است؛ خانه روشن یعنی حداقل یک عادت انجام شده.",color=muted,fontSize=10.sp)}}
    item{CardPanel{Text("دستاوردها",color=ink,fontWeight=FontWeight.Bold,fontSize=16.sp);Achievement("🌱","شروع قدرتمند","اولین عادتت را ثبت کن",totalDone>=1);Achievement("🔥","هفته پرتلاش","۷ روز فعال",currentStreak>=7);Achievement("💎","متعهد","۵۰ بار انجام عادت",totalDone>=50);Achievement("👑","افسانه‌ای","رسیدن به سطح ۱۰",level>=10)}}
   }
   else->LazyColumn(Modifier.fillMaxSize().padding(padding).padding(17.dp),verticalArrangement=Arrangement.spacedBy(13.dp),contentPadding=PaddingValues(bottom=24.dp)){
    item{SectionTitle("فروشگاه پاداش","REWARD STORE")}
    item{CardPanel{Text("موجودی کیف پول",color=muted);Text("🪙 $coins سکه",color=gold,fontSize=30.sp,fontWeight=FontWeight.Black);Text("با انجام هر عادت ۵ سکه و با مأموریت روزانه ۲۵ سکه بگیر.",color=muted,fontSize=11.sp)}}
    listOf(Triple("☕","استراحت دلخواه",100),Triple("🎮","۳۰ دقیقه بازی",150),Triple("🍿","دیدن فیلم",250),Triple("🌟","جایزه ویژه",500)).forEach{reward->item{CardPanel{Row(verticalAlignment=Alignment.CenterVertically){Text(reward.first,fontSize=29.sp);Column(Modifier.weight(1f)){Text(reward.second,color=ink,fontWeight=FontWeight.Bold);Text("${reward.third} سکه",color=muted,fontSize=11.sp)};Button(enabled=coins>=reward.third,onClick={coins-=reward.third;p.edit().putInt("coins",coins).apply();toast="خرید ثبت شد!"},colors=ButtonDefaults.buttonColors(containerColor=purple)){Text("خرید")}}}}}
    item{CardPanel{Text("⚙️ اطلاعات برنامه",color=ink,fontWeight=FontWeight.Bold);Text("Habit Quest نسخه 2.0",color=purple);Text("کاملاً آفلاین • اطلاعات فقط روی دستگاه شما • بدون نیاز به ساخت حساب",color=muted,fontSize=12.sp);TextButton(onClick={p.edit().putInt("coins",0).apply();coins=0;toast="موجودی سکه صفر شد"}){Text("بازنشانی سکه‌ها",color=muted)}}}
   }
  }
 }
 if(showAdd)AlertDialog(onDismissRequest={showAdd=false},title={Text("ساخت عادت جدید")},text={Column(verticalArrangement=Arrangement.spacedBy(10.dp)){OutlinedTextField(value=newName,onValueChange={newName=it},label={Text("نام عادت")},singleLine=true);OutlinedTextField(value=newEmoji,onValueChange={newEmoji=it},label={Text("ایموجی دلخواه")},singleLine=true);Text("مثلاً: مطالعه، ورزش، مدیتیشن، تمرین زبان",color=muted,fontSize=11.sp)}},confirmButton={TextButton(onClick={if(newName.isNotBlank()){habits.add(Habit(System.currentTimeMillis(),newName.trim(),newEmoji.ifBlank{"⚡"}));save();newName="";newEmoji="⚡";showAdd=false}}){Text("ایجاد عادت")}},dismissButton={TextButton(onClick={showAdd=false}){Text("انصراف")}})
 if(toast.isNotBlank())LaunchedEffect(toast){kotlinx.coroutines.delay(1800);toast=""}
}

private fun habitsAdd(list:MutableList<Habit>,h:Habit){list.add(h)}

@Composable fun CardPanel(content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxWidth().background(surface,RoundedCornerShape(20.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}
@Composable fun SectionTitle(fa:String,en:String){Text(en,color=purple,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text(fa,color=ink,fontSize=25.sp,fontWeight=FontWeight.ExtraBold)}
@Composable fun StatTile(icon:String,value:String,label:String,modifier:Modifier=Modifier){Column(modifier.background(surface,RoundedCornerShape(16.dp)).padding(vertical=13.dp,horizontal=8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){Text(icon,fontSize=19.sp);Text(value,color=ink,fontWeight=FontWeight.ExtraBold,fontSize=18.sp);Text(label,color=muted,fontSize=10.sp)}}
@Composable fun HabitRow(h:Habit,today:String,onToggle:(Boolean)->Unit,onDelete:()->Unit){CardPanel{Row(verticalAlignment=Alignment.CenterVertically){Text(h.emoji,fontSize=27.sp);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(h.name,color=ink,fontWeight=FontWeight.Bold,fontSize=15.sp);Text("${h.done.size} بار تکمیل شده",color=muted,fontSize=10.sp)};Checkbox(checked=today in h.done,onCheckedChange=onToggle,colors=CheckboxDefaults.colors(checkedColor=mint,uncheckedColor=muted))};Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){TextButton(onClick=onDelete){Text("حذف عادت",color=Color(0xFFFF7D86),fontSize=11.sp)}}}}
@Composable fun ChallengeCard(emoji:String,title:String,desc:String,value:Int,target:Int,period:String){CardPanel{Row(verticalAlignment=Alignment.CenterVertically){Text(emoji,fontSize=27.sp);Column(Modifier.weight(1f)){Text(title,color=ink,fontWeight=FontWeight.Bold,fontSize=17.sp);Text(desc,color=muted,fontSize=11.sp)};Text("$value / $target",color=mint,fontWeight=FontWeight.Bold,fontSize=13.sp)};LinearProgressIndicator(progress={(value.toFloat()/target).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=mint,trackColor=surface2);Text(if(value>=target)"🎉 چالش تکمیل شد!" else:"$period • ${(target-value).coerceAtLeast(0)} روز باقی‌مانده تا هدف",color=muted,fontSize=10.sp)}}
@Composable fun Achievement(icon:String,title:String,desc:String,unlocked:Boolean){Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Text(icon,fontSize=24.sp);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(title,color=if(unlocked)gold else muted,fontWeight=FontWeight.Bold);Text(desc,color=muted,fontSize=10.sp)};Text(if(unlocked)"✓" else "🔒",color=if(unlocked)mint else muted)}}
@Composable fun BarChart(values:List<Int>){Canvas(Modifier.fillMaxWidth().height(135.dp)){val max=(values.maxOrNull()?:0).coerceAtLeast(1);val gap=size.width/values.size;values.forEachIndexed{i,v->val h=(v.toFloat()/max)*(size.height-8f);drawRoundRect(color=if(i==values.lastIndex)mint else purple,topLeft=Offset(i*gap+gap*.18f,size.height-h),size=Size(gap*.64f,h.coerceAtLeast(5f)),cornerRadius=androidx.compose.ui.geometry.CornerRadius(10f))}}}
