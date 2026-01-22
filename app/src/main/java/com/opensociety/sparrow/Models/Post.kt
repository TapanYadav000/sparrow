package com.opensociety.sparrow.Models

class Post {
    var postUrl: String = ""
    var caption: String = ""
    var profileLink: String? = null

    constructor()

    constructor(postUrl: String, caption: String) {
        this.postUrl = postUrl
        this.caption = caption
    }

    constructor(postUrl: String, caption: String, profileLink: String) {
        this.postUrl = postUrl
        this.caption = caption
        this.profileLink = profileLink
    }
}