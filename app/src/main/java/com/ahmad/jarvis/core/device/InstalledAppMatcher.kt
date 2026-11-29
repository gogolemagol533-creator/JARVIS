package com.ahmad.jarvis.core.device
data class InstalledAppEntry(val name: String, val packageName: String)
sealed class AppMatchResult { data class Found(val app: InstalledAppEntry):AppMatchResult(); data class Ambiguous(val matches:List<InstalledAppEntry>):AppMatchResult(); object NotFound:AppMatchResult() }
object InstalledAppMatcher {
 fun resolve(query:String,apps:List<InstalledAppEntry>):AppMatchResult {
  val q=query.trim(); if(q.isEmpty()) return AppMatchResult.NotFound
  val exact=apps.filter{it.name.equals(q,true)||it.packageName.equals(q,true)}.distinctBy{it.packageName}
  if(exact.size==1)return AppMatchResult.Found(exact.first()); if(exact.size>1)return AppMatchResult.Ambiguous(exact)
  val partial=apps.filter{it.name.contains(q,true)||it.packageName.contains(q,true)}.distinctBy{it.packageName}
  return when(partial.size){0->AppMatchResult.NotFound;1->AppMatchResult.Found(partial.first());else->AppMatchResult.Ambiguous(partial)}
 }
}
