package com.d208.codespeed.data.preferences

import android.content.Context
import org.json.JSONArray

internal class SearchSharedPreference(context: Context) {

    private val prefs = context.getSharedPreferences("SEARCH_KEYWORD", Context.MODE_PRIVATE)

    /**
     * 내 검색이 키워드 리스트 가져오기
     * decodeJsonArray를 통해 String 형태의 json을 deocde함
     * @return 키워드 리스트(List<String>)
     * */
    fun getKeywordList(): List<String> {
        return decodeJsonArray(prefs.getString("SEARCH_KEYWORD", null))
    }

    /**
     * SharedPreference에 키워드 저장
     * @param keyword - 저장할려는 keyword
     * */
    fun addKeyword(keyword: String) {
        val baseList = getKeywordList().toMutableList()
        if(baseList.contains(keyword)){
            baseList.remove(keyword)
        }
        val jsonArray = JSONArray()

        jsonArray.put(keyword)
        baseList.forEach { data ->
            jsonArray.put(data)
        }

        prefs.edit().putString("SEARCH_KEYWORD", jsonArray.toString()).apply()
    }

    /**
     * 키워드 삭제
     * @param1 baseList - 현재 가지고 있는 키워드 리스트
     * @param2 index - 현재 리스트의 크기
     * */
    fun removeKeyword(baseList: List<String>, index: Int) {
        val jsonArray = JSONArray()
        // 현재 인덱스에는 저장하지 않음!
        baseList.forEachIndexed { listIndex, keyword ->
            if (listIndex != index) jsonArray.put(keyword)
        }
        prefs.edit().putString("SEARCH_KEYWORD", jsonArray.toString()).apply()
    }

    // 전체 리스트 삭제
    fun removeAllKeyword() {
        prefs.edit().remove("SEARCH_KEYWORD").apply()
    }

    /**
     * json형태의 String을 받아서 파싱 후 return
     * @param json - Json형태의 String
     * @return 파싱 후 List<String>
     * */
    private fun decodeJsonArray(json: String?): List<String> {
        val keywordList = mutableListOf<String>()

        if (json != null) {
            val jsonArray = JSONArray(json)
            for (idx in 0 until jsonArray.length()) {
                keywordList.add(jsonArray.optString(idx))
            }
        }
        return keywordList
    }
}