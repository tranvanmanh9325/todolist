package io.github.tranvanmanh9325.todolist

import android.app.Application
import io.github.tranvanmanh9325.todolist.data.Repository
import io.github.tranvanmanh9325.todolist.data.TokenStore

class TodoApp : Application() {
    val repository by lazy { Repository(BuildConfig.API_URL, TokenStore(this)) }
}
