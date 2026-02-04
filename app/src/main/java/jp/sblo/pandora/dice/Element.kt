package jp.sblo.pandora.dice

class Element {
    var mDic: IdicInfo? = null
    var mAttr: Byte = 0
    var mIndex: String? = null
    var mDisp: String? = null
    var mTrans: String? = null
    var mSample: String? = null
    var mPhone: String? = null

    constructor(parent: IdicInfo) {
        mDic = parent
    }

    constructor()
}
