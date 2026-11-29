package com.ahmad.jarvis.core.accessibility
data class ScreenElement(val index:Int,val text:String,val description:String,val className:String,val clickable:Boolean,val editable:Boolean,val scrollable:Boolean) { val label:String get() = text.ifBlank { description } }
object ScreenElementMatcher {
 fun resolve(elements:List<ScreenElement>,query:String):ScreenElement? {
  val q=query.trim(); if(q.isEmpty()) return null
  val exact=elements.filter{it.label.equals(q,true)}
  if(exact.size==1)return exact.first()
  if(exact.size>1)return null
  return elements.filter{it.label.contains(q,true)}.singleOrNull()
 }
 fun ambiguityCount(elements:List<ScreenElement>,query:String):Int {
  val q=query.trim(); if(q.isEmpty())return 0
  val exact=elements.filter{it.label.equals(q,true)}
  return if(exact.isNotEmpty()) exact.size else elements.count{it.label.contains(q,true)}
 }
}