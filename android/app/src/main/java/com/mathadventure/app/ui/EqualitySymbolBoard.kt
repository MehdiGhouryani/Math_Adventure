@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package com.mathadventure.app.ui
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.ui.theme.AdventurePalette

/** Shows quantities first, then the equality relation; unequal is verbal only (no ≠ glyph). */
@Composable
internal fun EqualitySymbolBoard(leftCount:Int,rightCount:Int,leftLabelFa:String,rightLabelFa:String,objectAssetId:String,answerOptions:List<String>,enabled:Boolean,onSelect:(String)->Unit) {
 Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
   EqualityQuantityCard(leftLabelFa,leftCount,objectAssetId,Modifier.weight(1f))
   Text("؟",fontSize=25.sp,fontWeight=FontWeight.Bold,color=AdventurePalette.tealDark)
   EqualityQuantityCard(rightLabelFa,rightCount,objectAssetId,Modifier.weight(1f))
  }
  Text("آیا تعداد دو گروه برابر است؟",color=AdventurePalette.muted,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   answerOptions.forEach { option ->
    OutlinedButton(onClick={onSelect(option)},enabled=enabled,modifier=Modifier.weight(1f).heightIn(min=60.dp).semantics(mergeDescendants=true) {
      contentDescription=if(option=="equal") "نماد مساوی" else "گروه‌ها برابر نیستند"
     },shape=RoundedCornerShape(14.dp)) {
     Text(when(option){"equal"->"=";"different"->"برابر نیستند";else->option},fontSize=if(option=="equal")30.sp else 15.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,color=AdventurePalette.tealDark)
    }
   }
  }
 }
}
@Composable
private fun EqualityQuantityCard(labelFa:String,count:Int,assetId:String,modifier:Modifier=Modifier) {
 Card(modifier.semantics{contentDescription="$labelFa، ${count.toPersianDigits()} شیء"},shape=RoundedCornerShape(15.dp),colors=CardDefaults.cardColors(containerColor=AdventurePalette.cream)) {
  Column(Modifier.fillMaxWidth().padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)) {
   Text(labelFa,color=AdventurePalette.tealDark,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center)
   FlowRow(Modifier.fillMaxWidth(),maxItemsInEachRow=4,horizontalArrangement=Arrangement.Center,verticalArrangement=Arrangement.spacedBy(3.dp)) {
    repeat(count) { index ->
     Surface(Modifier.size(34.dp).semantics{contentDescription="$labelFa، شیء ${(index+1).toPersianDigits()}"},color=AdventurePalette.softGreen,shape=RoundedCornerShape(50)) {
      Box(contentAlignment=Alignment.Center){CountingObjectToken(assetId,Modifier.size(23.dp))}
     }
    }
   }
   Text(count.toPersianDigits(),fontSize=20.sp,fontWeight=FontWeight.Bold,color=AdventurePalette.ink)
  }
 }
}
