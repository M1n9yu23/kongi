/*
 * Copyright 2026 MinGyu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.debugyu.kongi.ui.house

import com.debugyu.kongi.core.pixelart.PixelGrid

/**
 * The bamboo grove behind the house: near stalks over far ones, and two hills.
 *
 * Empty where the sky shows. See [SceneMaterials] for the symbols.
 */
internal object BambooGroveArt {
    /** The whole backdrop without what moves in it, down to the row above the yard. */
    val Backdrop = SceneArt(
        left = -20,
        top = -86,
        art = """
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH....................................................................H.....HHHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH...HHH....HHHHH..HH.HHH..HH....................................................................HH...HHHHHHH..HH.....HHHH....HH.HHH..HH...HHH..HHHH..HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH..HHHH....HHHHHH.HHHHHH..HH.....................................................................HH.HH.HHHHH..HH.....HHHHHH..HH.HHH..HH...HHH..HH.HHHHHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH.HH.HH....HHHH.HHHHHHHH..HH......................................................................HHH..HHHHH..HH.....HHHHHHH.HH.HHH..HH...HHH..HH..HHHHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHHHH..HH....HHHH..HHH.HHH..HH.....................................................................H...H.HHHHH..HH.....HHHH.H.HHH.HHH..HH...HHH..HH...HHHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH..H.HH....HHHH.H.HHHHHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HHH.HHH.HHH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHHHHHH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HHHHHHHHHHH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHHH.HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH.HHHHH.HH...HH....HHHH.....HHHH....HH....HHHH.HHHH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHHHH.HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH.HHHHH.HH...HH....HHHH.....HHHH....HH....HHHHH..HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .lHG...HH..lHG..HH...HH....GHGH.....HlHG....HH..HHHgHH...HH.HgH..HH...........................................................................HHHgH..HH.....HlHG....HH.lHG..HH...lHG..HH....HgH..HH
            .HgH...HH..HgH..HH...HH....HlHH.....HHgH....HH.HHHGHGH...HH.lHG..HH...........................................................................HHlHG..HH.....HHgH....HH.HgH..HH...HgH..HH....lHG..HH
            .GHG...HH..GHG..HH...HH....lHGH.....HlHG....HHH.H.HlHH...HH.HgH..HH...........................................................................HHHGH..HH.....HlHG....HH.lHG..HH...lHG..HH....HgH..HH
            .HlH...HH..HlH..HH...HH....HgHH.....HHgH....HH....lHGH...HH.lHG..HH...........................................................................HHlHl..HH.....HHgH....HH.HgH..HH...HgH..HH....lHG..HH
            .lgG...HHHHlgG..HHH..HH.H..lgGH.....HlgG....HH....lgGH...HH.lgG..HH...........................................................................HHlgG.HHH.....HGGG....HH.lgG..HH...GGG..HH....lgG..HH
            .lgG...HH.HHHG..HHHH.HHHH..lgGH.....HGGG....HH....lgGH...HH.lgG..HH...........................................................................HHlgGHHHH.....Hlll....HHHlgG..HH...lll..HH....lgG..HH
            .lgG...HH..HHH..HH.HHHHH...lgGH.....Hlll....HH....lgGH...HH.GGG..HH...........................................................................HHlgGH.HH.....HlgG....HH.lgG..HH...lgG..HH....GGG..HH
            .lgG...HH..lHGHHHH..HHHHH.HlgGH.....HlgG....HH....lgGH...HH.lll..HH....................................................................H.....HHHlgG..HH.....HlgG....HH.GGGH.HH...lgG..HH....lll..HH
            .lgG...HH..lgG.HHH.H.HHHHHHlgGH.....HlgG....HHHH..lgGH...HH.lgG..HHH.....H.............................................................HH...HHHHlgGH.HH.....HlgG....HH.lll.HHH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HHH...lgGH.....HlgG....HH.HHHlgGH...HH.lgG..HHHH...HH..............................................................HH.HH.HHlgG..HH.....HlgG...HHH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH..HHlgGH...HH.lgG..HH.HH.HH................................................................HHH..HHlgG..HH.....HlgGH.HHHH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....GGGH.....HlgG....HH...HlgGH...HH.lgG..HH..HHH................................................................H...H.HHlgG..HH.....HlgGHHH.HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lllH.....HlgG....HH....GGGH...HH.lgG..HH.H...H.....................................................................HHlgG..HH.....HlgG...HHH.lgG..HH...lgG..HH....lgG..HH
            .GGG...HH..GGG..HH...HH....lgGH.....HlgG....HH....lllH...HH.lgG..HH...........................................................................HHGGG..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lll...HH..lll..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH...........................................................................HHlll..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH...........................................................................HHlgG..HH.....HGGG....HH.lgG..HH...GGG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HGGG....HH....lgGH...HH.lgG..HH...........................................................................HHlgG..HH.....Hlll....HH.lgG..HH...lll..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....Hlll....HH....lgGH...HH.GGG..HHHH.........................................................................HHlgG..HH.....HlgG....HH.lgG..HH...lgG..HH....GGG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lll..HH.HHH.......................................................................HHlgG..HH.....HlgG....HH.GGG..HH...lgG..HH....lll..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH..HHH......................................................................HHlgG..HH.....HlgG....HH.lll..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH...H.HH....................................................................HHlgG..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH......H....................................................................HHlgG..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgGHHHH...HH....GGGH.....HlgG....HH....lgGH...HH.lgG..HH...........................................................................HHlgG..HH.....HlgG....HH.lgG.HHH...lgG..HH....lgG..HH
            .lgG...HH..lHHH.HH..HHH....lllH.....HlgG....HH....GGGH...HH.lgG..HH...........................................................................HHlgG..HH.....HlgG....HHHlgGHHHH...lgG..HH....lgG..HH
            .GGG...HH..HHHHHHH.HHHH....lgGH.....HlgG....HH....lllH.HHHH.lgG..HH...........................................................................HHGGG..HH.....HlgG....HHHlgGH.HH...lgG..HH....lgG..HH
            .lll...HHHHlHl.HHHHH.HH....lgGH.....HlgG....HH....lgGHHH.HH.lgG..HH...........................................................................HHlll..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HHH.lgG..HHH..HH....lgGH.....HlgG....HH....lgGHH..HH.lgG..HH...........................................................................HHlgG..HH.....HGGG....HHHlgGH.HH...GGG..HH..H.lgG.HHH
            .lgG...HH..lgG.HHH.H.HH....lgGH.....HGGGHH..HH....lgGH...HH.lgG..HH...........................................................................HHlgG..HH.....Hlll....HH.lgG..HH...lll..HH..HHlgGHHHH
            .lgG...HH..lgG..HH...HH....lgGH.....HlllHHH.HH....lgGH...HH.GGG..HH...........................................................................HHlgG..HH.....HlgG....HH.lgG..HH...lgG..HH...HHGHH.HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG.H.HHH....lgGH...HH.lll..HH...........................................................................HHlgG..HH.....HlgG....HH.GGG..HH...lgG..HH....HHH..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH........................................................................HHHHHlgGH.HH.....HlgG....HH.lll..HH...lgG..HH...HlgGH.HH
            HlgG..HHH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH.......................................................................HHHHHHlgGHHHH.....HlgG....HH.lgGHHHH...lgG..HH....lgG..HH
            HHgG.HHHH..lgG..HH...HH....lgGHHHHHHHlgGHH..HH....lgGH...HH.lgG..HH.....................................................................HHHHHHHHlgGHHHHH....HlgG....HH.lgGH.HH...lgG..HH....lgG..HH
            .HHGHH.HH..lgG..HH...HH....GGGHHHHHHHlgGHHHHHH....lgGH...HHHlgG..HH....................................................................HHHHHHHHHlgGHHHHHHH..HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lHHH..HH..lgG..HH...HH....lllHHHHHHHlgGHHHHHHHHHHGGGH...HH.lgG..HH...................................................................HHHHHHHHHHlgGHHHHHHHH.HlgG....HHHlgG..HH...lgG..HH....lgG..HH
            .HGG.H.HH..GGG..HH...HH..HHlgGHHHHHHHlgGHHHHHHHHHHlllH...HH.lgGH.HH..................................................................HHHHHHHHHHHGGGHHHHHHHHHHlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lll...HH..lll..HH...HH.HHHlgGHHHHHHHlgGHHHHHHHHHHlgGHH..HH.lgG.HHH.................................................................HHHHHHHHHHHHlllHHHHHHHHHHlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHH.lgG..HH................................................................HHHHHHHHHHHHHlgGHHHHHHHHHHGGG....HH.lgG..HH...GGG..HH....lgG..HH
            .lgG...HH..lgG..HH...HHHHHHlgGHHHHHHHGGGHHHHHHHHHHlgGHHHHHH.lgG..HH...............................................................HHHHHHHHHHHHHHlgGHHHHHHHHHHlllHH..HH.lgG..HH...lll..HH....lgG..HH
            .lgG...HH..lgG..HH...HHHHHHlgGHHHHHHHlllHHHHHHHHHHlgGHHHHHH.GGG..HH...............................................................HHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHH.lgG..HH...lgG..HH....GGG..HH
            .lgG...HHHHlgG..HH...HHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlll..HH..............................................................HHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHH.GGG..HH...lgG..HH....lll..HH
            .lgG...HH.HHHG..HH..HHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH.............................................................HHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlll..HH...lgG..HH....lgG..HH
            .lgG...HH..HHH..HH.HHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH............................................................HHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lHGHHHHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHH............................................................HHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG.HHHHHHHHHHHHGGGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHH...........................................................HHHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGH.HH...lgG..HH....lgG..HH
            .lgGJJJHHJ.lgG..HHHHHHHHHHHlllHHHHHHHlgGHHHHHHHHHHGGGHHHHHHHlgGHHHH.............................................JJJJJJJJJ....HHHHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHH...lgG..HH....lgG..HH
            JGGGJJJHHJJGGG..HHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlllHHHHHHHlgGHHHH...........................................JJJJJJJJJJJJJ.HHHHHHHHHHHHHHHHHHHHGGGHHHHHHHHHHlgGHHHHHHHlgGHHHH...lgG..HH....lgG..HH
            JlllJJJHHJJlllJHHHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHH.........................................JJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHHHHHlllHHHHHHHHHHlgGHHHHHHHlgGHHHH...lgG..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHH.......................................JJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHHHHlgGHHHHHHHHHHGGGHHHHHHHlgGHHHHH..GGG..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHHHHHHHHHHlgGHHHHHHHGGGHHHHHHHHHHlgGHHHHHHHlgGHHHHH.....................................JJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlllHHHHHHHlgGHHHHHH.lll..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHJHHHHHHHHlgGHHHHHHHlllHHHHHHHHHHlgGHHHHHHHGGGHHHHHH...................................JJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgG..HH....GGG..HH
            JlgGJJJHHJJlgGJJHHHHJHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlllHHHHHHH.................................JJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHGGGHHHHHHHlgG..HH....lll..HH
            JlgGJJJHHJJlgGJJHHHJJHHJJHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHH...............................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlllHHHHHHHlgG..HH....lgG..HH
            JlgGJJJHHJJlgGHHHHJJJHHJJJJlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHH.............................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgG..HH....lgG..HH
            JlgGJJJHHJJlgGHJHHJJJHHJJJJlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHH...........................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgG..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJGGGHJJHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHH........................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGH.HH....lgG..HH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlllHJJJJJHlgGHHHHHHHHHHGGGHHHHHHHlgGHHHHHHHHHH......................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGHHHH....lgG..HH
            JGGGJJJHHJJGGGJJHHJJJHHJJJJlgGHJJJJJHlgGHHHHHHHHHHlllHHHHHHHlgGHHHHHHHHHHH...................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHGGGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGHHHH....lgG..HH
            HlllJJHHHJJlllJJHHJJJHHJJJJlgGHJJJJJHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHHH...............JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlllHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGHHHH....lgG..HH
            HHgGJHHHHJJlgGJJHHJJJHHHHJJlgGHJJJJJHlgGJHHHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHHHH............JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGHHHHHHHHHHGGGHHHHHHHlgGHHHHHHHGGGHHHH....lgG.JHH
            JHHGHHJHHJJlgGJJHHJJJHHJHHHlgGHJJJJJHGGGJJJHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHHHH.........JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJHHHHHHHHHlllHHHHHHHlgGHHHHHHHlllHHHHH...lgGJJHH
            JlHHHJJHHJJlgGJJHHJJJHHJJHHlgGHJJJJJHlllJJJJHHHHHHlgGHHHHHHHGGGHHHHHHHHHHHHHH.....JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGHHHHHH..GGGJJHH
            JHgGJHJHHJJlgGJJHHJJJHHJJJHlgGHJJJJJHlgGJJJJHHHHHHlgGHHHHHHHlllHHHHHHHHHHHHHHH..JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJHHHHlgGHHHHHHHGGGHHHHHHHlgGHHHHHH..lllHHHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJHHHlgGHHHHHHHlgGHHHHHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJJHHHlgGHHHHHHHlllHHHHHHHlgGHHHHHHHJlHHHJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJHHlgGHHHHHHHlgGHHHHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHHJHHJHlgGHHHHHHHlgGHHHHHHHlgGHHHHHJJJHHHJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJJHlgGHHHHHHHlgGHHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHHHHJJHlgGHHHHHHHlgGHHHHHHHlgGHHHHJJHHlHGJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJGGGHJJJJJHlgGJJJJHHJJJJlgGHHHHHHHlgGHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJJHJHlgGHHHHHHHlgGHHHHHHHlgGHHHHJJHJlgGJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlllHJJJJJHlgGJJJJHHJJJJGGGHHHHHHHlgGHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJHHHJJJJJHlgGJHHHHHHlgGHHHHHHHlgGHHHHJJJJlgGJJHH
            JGGGJJJHHJJGGGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJJJlllHHHHHHHlgGHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHGGGHHHHJJJJJHlgGJJJHHHHlgGHHHHHHHlgGJJHHJJJJlgGJJHH
            JlllJJJHHJJlllJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJJJlgGHHHHHHHlgGHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlllHJHHJJJJJHlgGJJJJHHHlgGHHHHHHHlgGJJHHJJJJlgGJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJJJlgGHJJHHHHlgGHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJJJJHGGGJJJJHHHlgGHHHHHHHGGGJJHHJJJJlgGJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHGGGJJJJHHJJJJlgGHJJJHHHlgGHJHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGHJHHJJJJJHlllJJJJHHJlgGHHHHJJJlllJJHHJJJJlgGJJHH
        """,
    )

    /** The leaves on the near stalks, which the wind presses down, from the first painted to the last. */
    val Sprigs: List<Sprig> = listOf(
        Sprig(0, -86, SprigShape.Drooping, flipped = true, beat = 0),
        Sprig(0, -42, SprigShape.Drooping, flipped = true, beat = 2),
        Sprig(10, -20, SprigShape.Slanting, flipped = false, beat = 3),
        Sprig(10, -81, SprigShape.Slanting, flipped = true, beat = 0),
        Sprig(20, -70, SprigShape.Drooping, flipped = false, beat = 0),
        Sprig(10, -48, SprigShape.Drooping, flipped = true, beat = 2),
        Sprig(20, -26, SprigShape.Slanting, flipped = false, beat = 3),
        Sprig(10, -4, SprigShape.Drooping, flipped = true, beat = 0),
        Sprig(33, -85, SprigShape.Drooping, flipped = false, beat = 2),
        Sprig(23, -52, SprigShape.Drooping, flipped = true, beat = 3),
        Sprig(23, -41, SprigShape.Slanting, flipped = true, beat = 0),
        Sprig(33, -30, SprigShape.Drooping, flipped = false, beat = 0),
        Sprig(23, -19, SprigShape.Drooping, flipped = true, beat = 1),
        Sprig(33, -80, SprigShape.Slanting, flipped = true, beat = 0),
        Sprig(33, -69, SprigShape.Slanting, flipped = true, beat = 1),
        Sprig(33, -47, SprigShape.Drooping, flipped = true, beat = 2),
        Sprig(33, -25, SprigShape.Drooping, flipped = true, beat = 3),
        Sprig(43, -14, SprigShape.Slanting, flipped = false, beat = 3),
        Sprig(127, -84, SprigShape.Slanting, flipped = false, beat = 0),
        Sprig(117, -73, SprigShape.Slanting, flipped = true, beat = 0),
        Sprig(127, -62, SprigShape.Slanting, flipped = false, beat = 1),
        Sprig(117, -51, SprigShape.Slanting, flipped = true, beat = 1),
        Sprig(117, -18, SprigShape.Slanting, flipped = true, beat = 3),
        Sprig(117, -7, SprigShape.Drooping, flipped = true, beat = 0),
        Sprig(140, -82, SprigShape.Slanting, flipped = false, beat = 2),
        Sprig(140, -71, SprigShape.Drooping, flipped = false, beat = 2),
        Sprig(140, -49, SprigShape.Drooping, flipped = false, beat = 0),
        Sprig(140, -38, SprigShape.Slanting, flipped = false, beat = 0),
        Sprig(140, -16, SprigShape.Slanting, flipped = false, beat = 1),
        Sprig(150, -57, SprigShape.Drooping, flipped = false, beat = 1),
        Sprig(140, -46, SprigShape.Drooping, flipped = true, beat = 2),
        Sprig(140, -35, SprigShape.Slanting, flipped = true, beat = 2),
        Sprig(150, -24, SprigShape.Slanting, flipped = false, beat = 3),
        Sprig(-16, -84, SprigShape.Drooping, flipped = false, beat = 1),
        Sprig(-26, -51, SprigShape.Drooping, flipped = true, beat = 2),
        Sprig(-26, -40, SprigShape.Drooping, flipped = true, beat = 3),
        Sprig(-16, -18, SprigShape.Slanting, flipped = false, beat = 0),
        Sprig(-16, -84, SprigShape.Drooping, flipped = true, beat = 2),
        Sprig(-6, -29, SprigShape.Drooping, flipped = false, beat = 1),
        Sprig(-16, -7, SprigShape.Slanting, flipped = true, beat = 2),
        Sprig(150, -71, SprigShape.Drooping, flipped = true, beat = 3),
        Sprig(160, -60, SprigShape.Drooping, flipped = false, beat = 0),
        Sprig(160, -49, SprigShape.Drooping, flipped = false, beat = 1),
        Sprig(160, -38, SprigShape.Slanting, flipped = false, beat = 1),
        Sprig(150, -27, SprigShape.Slanting, flipped = true, beat = 2),
        Sprig(160, -16, SprigShape.Slanting, flipped = false, beat = 2),
        Sprig(161, -69, SprigShape.Drooping, flipped = true, beat = 1),
        Sprig(161, -47, SprigShape.Drooping, flipped = true, beat = 2),
    )

    /** Leaves hanging to both sides of a twig. */
    val DroopingSprig: PixelGrid = PixelGrid.parse(
        """
            l.....l
            gl...lg
            .gg.gg.
            ..gGg..
            .G...G.
        """,
    )

    /** Leaves along a twig that slants away from its stalk. */
    val SlantingSprig: PixelGrid = PixelGrid.parse(
        """
            ll.....
            .ggl...
            ..Ggg..
            ...G.gl
            ......g
        """,
    )
}
