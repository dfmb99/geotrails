import {Button, Form} from "react-bootstrap";
import React from "react";
import useScrollTrigger from "@material-ui/core/useScrollTrigger";

export const SET_IDIOM = "SET_IDIOM"

interface SetIdiomAction {
    type: typeof SET_IDIOM
    data: Idiom
}

export type SetIdiomType = SetIdiomAction

export interface Idiom {
    footer: string
    idiom: string
    confirm: string
    redirect: string
    admin: {
        welcome: string
        genStats: string
        documentation: string
        users: string
        logs: string
        properties: string
        sentiment: string
    }
    changepwd: {
        confirm: string
        confirmation: string
        password: string
        success: string
        text: string
        already: string
    }
    header: {
        title: string,
        expired: string
        login: string,
        register: string
        loggedIn: string
        regSuccess: string
        exists: string
        notExists: string
        notFilled: string
        wrongPassword: string
        mailSent: string
        user: string
        forgotEmail: string
        forgotContent: string
        forgotConfirm: string
        forgotCancel: string
        edited: string
        types: string[]
        typesTitles: string[]
        click: string
        and: string
        noMore: string
        notAny: string
        del: string
        delAll: string
        notAllowed: string
        banTitle: string
        reason: string
        decision: string
        occurrences: string
        date: string
        time: string
        said: string
        alreadyExists:string
    },
    register: {
        title: string
        newAccount: string
        username: string
        email: string
        name: string
        password: string
        confirmation: string
        conf: string
        phone: string
        cellphone: string
        city: string
        country: string
        address: string
        dateOfBirth: string
        needed: string
        invalidMail: string
        weakPass: string
        strongPass: string
        wrongConfirmation: string
        badDate: string
        mandatory: string
    }
    docs: {
        title: string
        endpoints: string
        types: string
    },
    endpoints: {
        users: string
        system: string
        select: string
        ret: string
        parameters: string
        needed: string
        required: string
        optional: string
        defValue: string
        errors: string
        desc: string
        comments: string
        paths: string
        riskZones: string
    },
    types: {
        name: string
        required: string
        optional: string
    },
    login: {
        title: string
        username: string
        user: string
        password: string
        login: string
        insert: string
        forgot: string
    },
    paths: {
        search: string
        doSearch: string
        create: string
        welcome: string
        title: string
        description: string
        seeAll: string
        deleted: string
        updated: string
        mine: string
        all: string
        favs: string
        top: string
        answer: string
        near: string
        quiz:string
        noGeolocalization: string
        errorGeolocalization: string
        searchDist: string
        search2:string
        quizCancel:string
        quizSuccess:string
    },
    path: {
        title: string
        showLatLng: string
        desc: string
        titleBar: string
        descBar: string
        submit: string
        newPath: string
        listUserPaths: string
        listPaths: string
        delete: string
        deleted: string
        cancel: string
        changePic: string
        choosePic: string
        logout: string
        maxed: string
        text: string
        example: string
        topicsBar: string
        topics: string
        difficulty: string
        diffEmpty: string
        diffEasy: string
        diffMedium: string
        diffHard: string
        titleEmpty: string
        pointsEmpty: string
        topicsEmpty: string
        success: string
        marker: string
        reorder: string
        pathCreated: string
        distance: string
        open: string
        edit: string
        save: string
        mapText: string
        dangerPoint: string
        rating: string
        back: string
        more: string
        addFav: string
        delFav: string
        help: string
        helpInfo: string
        openPics: string
        quizCancel:string
        quizSuccess:string
        comments:string
        insertComment:string
    }

    forgot: string
    sidenav: {
        home: string,
        profile: string,
        backoffice: string,
        paths: string
        admin: string
        game: string
        reports: string
        quizzes: string
        newQuiz: string
        newQuestion: string
        groups : string
        myGroups:string
        newGroup:string
        checkPaths:string
        createPath:string
        checkGeopoints:string
        createGeopoint:string
        questionCancel: string
        aboutUs:string
    },
    profile: {
        username: string
        report: string
        reports: string
        email: string
        name: string
        password: string
        confirmation: string
        oldPass: string
        phone: string
        cellphone: string
        city: string
        country: string
        address: string
        dateOfBirth: string
        login: string
        logout: string
        changePass: string
        save: string
        saveChange: string
        retHome: string
        delete: string
        deleted: string
        changePic: string
        choosePic: string
        cancel: string
        sure: string
        confDelete: string
        badConfirm: string
        wrongPass: string
        deletePic: string
        error: string
        changed: string
        changeMail: string
        yes: string
        no: string
        invalidMail: string
        areYouSure: string
        areYouSureText: string
        settings: string
        edited:string
    },
    passEval: string[],
    allLogs: {
        title: string
        username: string
        ip: string
        host: string
        latlong: string
        city: string
        country: string
        instant: string
        rowsPerPage: string
        searchUser: string
        nameSearch: string
        search: string
        type: string
        olderLogs: string
    },
    allUsers: {
        username: string
        email: string
        dateOfBirth: string
        city: string
        country: string
        cellPhone: string
        phone: string
        address: string
        actions: string
        areYouSure: string,
        areYouSureText: string
        yes: string
        no: string
        promote: string
        promoteText: string
        confirm: string
        cancel: string
        role: string
        promoted: string
        deleted: string
        error: string
        usersPerPage: string
        searchUser: string
        nameSearch: string
        search: string
    },
    homepage: {
        slideTitle: string[]
        slideText: string[]
        slide1: string
        slide1Text: string
        slide2: string
        slide2Text: string
        slide3: string
        slide3Text: string
        slide4: string
        slide4Text: string
        slide5: string
        slide5Text: string
        trail: string
    }
    notFound: string
    expired: {
        expire: string
        text: string
        send: string
    },
    genStats: {
        entity: string
        bytes: string
        compIndexes: string
        compBytes: string
        indexes: string
        indexBytes: string
        count: string
    },
    graphs: {
        appEngine: string[]
        cloudStorage: string[]
        timestamps: string[]
        update: string
    },

    weather: {
        getWeather: string
        now: string
        humidity: string
        uvi: string
        wind: string
        forecast: string
    },
    stats: string

    game: {
        title: string
        play: string
        daily: string
        random: string
        exam: string
        custom: string
        type: string
        professor: string
        insert: string
        newQuestion: string
        newQuiz: string
        quizTitle: string
        titleEx: string
        quizType: string
        createRandom: string
        randomText: string
        createDiff: string
        diffText: string
        createPersonal: string
        personalText: string
        selectQuestion: string
        more: string
        nQuestions: string
        finishText: string
        back: string
        next: string
        finish: string
        showCode: string
        submit: string
        evaluation: string
        addQuestion: string
        instruction1: string
        instruction2: string
        instruction3: string
        instruction4: string
        instruction5 :string
        instruction6: string
        question: string
        diffEmpty: string
        diffEasy: string
        diffMedium: string
        diffHard: string
        diffVeryHard: string
        submitQuestion: string
        chooseType: string
        chooseQuestions: string
        code: string
        error: string
        warnQuestion: string
        warnRight: string
        warnDif: string
        warnAnswers: string
        rulesTitle: string
        rules1: string
        rules2: string
        rules3: string
        rules4: string
        rulesCancel: string
        rulesStart: string
        right: string
        wrong: string
        exit: string
        have: string
        level1: string
        level2: string
        level3: string
        level4: string
        win: string
        win1: string
        win2: string
        addQ: string
        submitQ:string
    }
    report: {
        intro: string
        getIntro: string
        related: string
        id: string
        text: string
        type: string
        newStatus: string
        successEdit: string
        file: string
        screenshots: string
        answer: string
        files: string
        description: string
        yes: string
        no: string
        submit: string
        cancel: string
        notFilled: string
        success: string
        desc: string
        feedback: string
        choose: string
        options: string[]
    }
    reports: {
        getMineIntro: string
        intro: string
        owner: string
        type: string
        status: string
        rowsPerPage: string
    }
    notifications: {}
    preferences: {
        title: string
        intro: string
        quizCompleted: string
        reportSubmited: string
        followTrail:string
        trailCommented:string
        reportSubmitted:string
        newGroupTitle:string
        newGroupTrail:string
        newGroupQuiz:string
        save: string
        cancel: string
    }
    map: {
        edit: string
        infoLocal: string
        infoDesc: string
        infoLocalDanger: string
        infoDescDanger: string
        save: string
    }
    quizzes:{
        title: string
        name: string
        questions: string
        download: string
        perPage: string
        downloadDetail: string
        error: string
    }
    properties: {
        androidExpiration: string
        expiration: string
        ptJson: string
        enJson: string
        save: string
        dialogTitle: string
        dialogText: string
        understood: string
    }
    sure: {
        message: string
        yes: string
        no: string
    }
    sentiment: {
        actions: string
        username: string
        id: number
        average: number
        decide: string
        text: string
        cause: string
        decision: string
        confirm: string
        cancel: string
        proof: string
    }
    leaderboard:{
        scoresTitle: string
        place: string
        user: string
        scores: string
        name: string
        email: string
        score: string
        close: string
        search: string
    }
    groups:{
        inviteLink:string
        insertTitle: string
        emptyTitle: string
        cancelGroup :string
        submitTitle : string
        welcome:string
        noGroups: string
        groupsTooltip:string
        deleteTooltip:string
        owner:string
        deleted:string
        linkCopied:string
    }
    group:{
        invited: string
        wantJoin: string
        accept: string
        deny: string
        welcome: string
        joined: string
        paths: string
        quizzes: string
        forum: string
        noPaths:string
        noQuizzes:string
        noForums: string
        forumTooltip:string
        pathTooltip: string
        quizTooltip: string
        pathRemoved:string
        quizRemoved:string
        titleRemoved: string
        addTitle: string
        addQuiz: string
        addPath: string
        copyInvite: string
        insertTitle: string
        insertPath:string
        insertQuiz:string
        cancelAction :string
        pathAdded:string
        titleAdded:string
        quizAdded:string
        invalidLink:string
        submitTitle:string
        inviteLink:string
        submitStuff:string
    }
    geopoints:{
        title: string
        titleBar: string
        select: string
        descBar: string
        submit: string
        cancel: string
        openPics: string
        construction: string
        rock: string
        mineral: string
        fossil: string
        dinosaur: string
        helpInfo: string
        geopoints: string
        create: string
        closeby: string
        open: string
        geoNear: string
        more: string
        maxPhoto: string
        deleted: string
        error: string
        created: string
        addedPic : string
        addPic: string
        submitPic: string
    }
}
