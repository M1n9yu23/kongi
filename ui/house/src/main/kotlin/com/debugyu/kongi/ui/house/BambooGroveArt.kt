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

/**
 * The bamboo grove behind the house: near stalks over far ones, and two hills.
 *
 * Empty where the sky shows. See [SceneMaterials] for the symbols.
 */
internal object BambooGroveArt {
    /** The whole backdrop, down to the row above the yard. */
    val Backdrop = SceneArt(
        left = -20,
        top = -86,
        art = """
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH..HHH..HHHHHH.....HHHH....HH....HHHH...HHHHHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHHH..HH.HHHH..HH...HH.HH.HHHH.....HHHH....HH....HHHHH..HHHHHH..HH...........................................................................HHHHHHHHH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHHHH.HHHHHHH..HH...HHHH..HHHH.....HHHH....HH....HHHHHH.HH.HHH..HH....................................................................H.....HHHHHH.HHH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH.HHHHH.HHH..HH...HH..H.HHHH.....HHHH...HHH....HHHHHHHHH.HHH..HH....................................................................HH...HHHHHHH..HHH....HHHHHH..HH.HHH..HH...HHH..HHHH..HHH..HH
            .HHH..HHH..HHH..HH...HH....HHHH....HHHHH..HHHH....HHHHHH.HHHHHH..HH.....................................................................HH.HH.HHHHH..HH.HH..HHHHHHHHHH.HHH..HH...HHH..HH.HHHHHH..HH
            .HHH.H.HHH.HHH..HH...HH....HHHH..HHHHHHH.HH.HH....HHHH.HHHHHHHH..HH......................................................................HHH..HHHHH..HH..H..HHHHHHHHHH.HHH..HH...HHH..HH..HHHHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.HHH.HHHHHH..HH....HHHH..HHH.HHH..HH.....................................................................H...H.HHHHH..HH.....HHHH.H.HHHHHHH..HH...HHH..HH...HHHH..HH
            .HHH...HH..HHH..HH...HH....HHHHH.H..HHHH..H.HH....HHHH.HHHHHHHH..HH...........................................................................HHHHH..HH.....HHHH....HHHHHH..HH...HHH..HH....HHH..HH
            .HHH...HHH.HHH.HHH...HH....HHHH.....HHHH....HH....HHHHH.HHH.HHH..HH...........................................................................HHHHHHHHH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HHHHHHHHHHH...HH....HHHH.....HHHH....HH....HHHH...HH.HHH..HH...........................................................................HHHHHH.HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH.HHHHH.HH...HH....HHHH.....HHHH....HH....HHHH.HHHH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH..HHH..HH...HH....HHHH.....HHHH....HH....HHHHHH.HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .HHH...HH.HHHHH.HH...HH....HHHH.....HHHH....HH....HHHHH..HH.HHH..HH...........................................................................HHHHH..HH.....HHHH....HH.HHH..HH...HHH..HH....HHH..HH
            .lHG...HH..lHG..HH...HH....GHGH.....HlHG....HH..HHHgHH...HH.HgH..HH.........................................................................HgHHHgH..HH.....HlHG....HH.lHG..HH...lHG..HH....HgH..HH
            .HgH...HH..HgH..HH...HH....HlHH.....HHgH....HH.HHHGHGH...HH.lHG..HH........................................................................HgHHHlHG..HH.....HHgHl...HHlHgHl.HH..lHgH..HH....lHG..HH
            .GHG...HH..GHG..HH...HH....lHGH.....HlHGH...HHH.H.HlHH...HH.HgH..HH......................................................................lH.H.HHHGH..HH.....HlHGHl..HlHlHGHlHH.lHlHG..HH....HgH..HH
            .HlH...HH..HlH..HH...HH....HgHH.....HHgHgH..HHg...lHGH...HlHlHG..HH......................................................................H....HHlHl..HH.....HHgH.Hg.gH.HgH.HgHgH.HgH.HHH...HlHG..HH
            .lgG...HHHHlgG..HHH..HH.H..lgGH.....HlgG.gg.gg....lgGH..lgg.lgG..HH...........................................................................HHlgG.HHH.....HGGG..gGgH.lgG..gGg..GGG.gHH..lglgG..HH
            .lgG...HH.HHHG..HHHH.HHHH..lgGH.....HGGG..gGgH....lgGH.ggGH.lgG..HH...........................................................................HHlgGHHHH.....Hlll.G..HGHlgG.GHH.G.lll..HH.gg.lgG..HH
            .lgG...HH..HHH..HH.HHHHH...lgGH.....Hlll.G..HG....lgGlg.GHH.GGG..HH...........................................................................HHlgGH.HH.....HlgG....HH.lgG..HH...lgG..HHGg..GGG..HH
            .lgG...HH..lHGHHHH..HHHHH.HlgGH.....HlgG....HH....lgGg...HH.lll..HH....................................................................H.....HHHlgG..HH.....HlgG....HH.GGGH.HH...lgG..HH..G.lll..HH
            .lgG...HH..lgG.HHH.H.HHHHHHlgGH.....HlgG....HHHH..lgGH...HH.lgG..HHH.....H.............................................................HH...HHHHlgGH.HH.....HlgG....HH.lll.HHH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HHH...lgGH.....HlgG....HH.HHHlgGH...HH.lgG..HHHH...HH..............................................................HH.HH.HHlgG..HH.....HlgG...HHH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH..HHlgGH...HH.lgG..HH.HH.HH................................................................HHH..HHlgGllHH.....HlgGH.HHHH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....GGGH.....HlgG....HH...HlgGH...HH.lgG..HH..HHH................................................................H...H.HHlgG.ggl.....HlgGHHH.HH.lgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lllH.....HlgG....HH....GGGH...HH.lgG..HH.H...H.....................................................................HHlgG..Ggg....HlgG...HHH.lgG..HH...lgGl.HH..l.lgG..HH
            .GGG...HH..GGG..HH...HH....lgGH.....HlgG....HH....lllH...HH.lgG..HH...........................................................................HHGGG..HG.gl..HlgG....HH.lgG..HH...lgGglHH.lg.lgG..HH
            .lll...HH..lll..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH...........................................................................HHlll..HH..g..HlgG....HH.lgG..HH...lgG.gHHgg..lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH...........................................................................HHlgG..HH.....HGGG....HH.lgGl.HH..lGGG..HHg...lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HGGG....HH....lgGH...HH.lgG..HH...........................................................................HHlgG..HH.....Hlll....HH.lgGglHH.lglll.GHH.G..lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....Hlll....HH....lgGH...HH.GGG..HHHH.........................................................................HHlgG..HH.....HlgG....HH.lgG.ggHgg.lgG..HH....GGG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lll..HH.HHH.......................................................................HHlgG..HH.....HlgG....HH.GGG..gGg..lgG..HH....lll..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG....HH....lgGH...HH.lgG..HH..HHH......................................................................HHlgG..HH.....HlgG....HH.lll.GHH.G.lgG..HH....lgG..HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG...lHH...llgGH...HH.lgG..HH...H.HH....................................................................HHlgG..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            llgG...HH..lgG..HH...HH....lgGH.....HlgG...glH..lglgGH...HH.lgG..HH......H....................................................................lllgG..HH.....HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            glgG...HH..lgGHHHH...HH....GGGH.....HlgG....gg.gg.lgGH...HH.lgG..HH.........................................................................lggHlgG..HH.....HlgG....HH.lgG.HHH...lgG..HH....lgG..HH
            .lgG...HH..lHHH.HH..HHH....lllH.....HlgG....HgGg..GGGH...HH.lgG..HH........................................................................ggGHHlgG..HH.....HlgGl...HHllgGHHHH...lgGl.HH..l.lgG..HH
            .GGG...HH..HHHHHHH.HHHH....lgGl.....llgG....GH..G.lllH.HHHH.lgG..HH......................................................................lg.G.HHGGG..HH.....HlgGgl..HlglgGH.HH...lgGglHH.lg.lgG..HH
            .lll...HHHHlHl.HHHHH.HH....lgGgl...lglgG....HH....lgGlHH.HHllgG..HH......................................................................g....HHlll..HH.....HlgG.gg.gg.lgG..HH...lgG.lHHgg.llgG..HH
            .lgG...HHH.lgG..HHH..HH....lgGHgg.ggHlgG....HH....lgGgl..HlglgG..HH...........................................................................HHlgG..HH.....HGGGl.gGgHllgGH.HH...GGG.gHHg.HglgG.HHH
            .lgG...HH..lgG.HHH.H.HH....lgGH.gGg.HGGGHH..HH....lgGHgg.gg.lgG..HH...........................................................................HHlgG..HH.....Hlllgl..HlglgG..HH...lll.GHH.gHHlgGHHHH
            .lgG...HH..lgG..HH...HH....lgGHG...GHlllHHH.HH....lgGH.gGgH.GGG..HH...........................................................................HHlgG..HH.....HlgG.gg.gg.lgG..HH...lgG..HHGg.HHGHH.HH
            .lgG...HH..lgG..HH...HH....lgGH.....HlgG.H.HHH....lgGHG..HG.lll..HH...........................................................................HHlgG..HH.....HlgG..gGgH.GGG..HH...lgG..HH..G.HHH..HH
            .lgG...HH..lgG..HH..lHH...llgGH.....HlgG....HH....lgGH...HH.lgG..HH........................................................................HHHHHlgGH.HH.....HlgG.G..HG.lll..HH...lgG..HH...HlgGH.HH
            HlgG..HHH..lgG..HH..glH..lglgGH.....HlgG....HH..lllgGH...HH.lgG..HH.......................................................................HHHHHHlgGHHHH.....HlgG....HH.lgGHHHH...lgG..HH....lgG..HH
            HHgG.HHHH..lgG..HH...gg.gg.lgGHHHHHHHlgGHH..HHlgg.lgGH...HH.lgG..HH.....................................................................HHHHHHHHlgGHHHHH....HlgG....HH.lgGH.HH...lgG..HH....lgG..HH
            gHHGHH.HH..lgG..HH...HgGg..GGGHHHHHHHlgGHHHHHggG..lgGH...HHHlgG..HH....................................................................HHHHHHHHHlgGHHHHHHH..HlgG....HH.lgG..HH...lgG..HH....lgG..HH
            .lHHH..HH..lgG..HH...GH..G.lllHHHHHHHlgGHHHlgHGHHHGGGH...HH.lgG..HH...................................................................HHHHHHHHHHlgGHHHHHHHH.HlgGll..HHHlgG..HH...lgGllHH....lgG..HH
            .HGG.H.HH..GGG..HH...HH..HHlgGHHHHHHHlgGHHHgHHHHHHlllH...HH.lgGH.HH..................................................................HHHHHHHHHHHGGGHHHHHHHHHHlgG.gglHH.lgG..HH...lgG.gHH....lgG..HH
            .lll...HH..lll..HH...HH.HHHlgGHHHHHHHlgGHHHHHHHHHHlgGHH..HH.lgG.HHH.................................................................HHHHHHHHHHHHlllHHHHHHHHHHlgG..GggH.lgG..HH...lgG..HHg...lgG..HH
            .lgG...HH..lgG..HH...HHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHH.lgG..HH................................................................HHHHHHHHHHHHHlgGHHHHHHHHHHGGG...GHlllgG..HH...GGG..HH.gl.lgG..HH
            .lgG...HH..lgG..HH...HHHHHHlgGHHHHHHHGGGHHHHHHHHHHlgGHHHHHH.lgG..HH...............................................................HHHHHHHHHHHHHHlgGHHHHHHHHHHlllHH.lggglgG..HH...lll..HH..g.lgG..HH
            .lgG...HH..lgG..HH...HHHHHHlgGHHHHHHHlllHHHHHHHHHHlgGHHHHHH.GGG..HH...............................................................HHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHggGH.lgG..HH...lgG..HH....GGG..HH
            .lgG...HHHHlgG..HH...HHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlll..HH..............................................................HHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGlgHGHH.GGG..HH...lgG..HH....lll..HH
            .lgG...HH.HHHG..HH..HHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH.............................................................HHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGgHHHHHHlll..HH...lgG..HH....lgG..HH
            .lgG...HH..HHH..HH.HHHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGlHHHHHllgG..HH............................................................HHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lHGHHHHHHlHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGglHHHlglgGHHHH............................................................HHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgG..HH...lgG..HH....lgG..HH
            .lgG...HH..lgGgHHHHlgHHHHHHGGGHHHHHHHlgGHHHHHHHHHHlgGHggHggHlgGHHHH...........................................................HHHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGH.HH...lgG..HH....lgG..HH
            .lgGJJJHHJ.lgG.gHHggHHHHHHHlllHHHHHHHlgGHHHHHHHHHHGGGHHgGgHHlgGHHHH.............................................JJJJJJJJJ....HHHHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHH.lllgG..HH....lgG..HH
            JGGGJJJHHJJGGG..HHgHHHHHHHHlgGHHHHHHHlgGllHHHHHHHHlllHGHHHGHlgGHHHH...........................................JJJJJJJJJJJJJ.HHHHHHHHHHHHHHHHHHHHGGGHHHHHHHHHHlgGHHHHHHHlgGHHHlgg.lgG..HH....lgG..HH
            JlllJJJHHJJlllJGHHHGHHHHHHHlgGHHHHHHHlgGHgglHHHHHHlgGlHHHHHllgGHHHH.........................................JJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHHHHHlllHHHHHHHHHHlgGHHHHHHHlgGHHggG..lgG..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHHHHHHHHHHlgGHHHHHHHlgGHHGggHHHHHlgGglHHHlglgGHHHHH.......................................JJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHHHHlgGHHHHHHHHHHGGGHHHHHHHlgGlgHGH..GGG..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHHHHHHHHHHlgGHHHHHHHGGGHHHGHglHHHlgGHggHggHlgGHHHHH.....................................JJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHHlgGHHHHHHHHHHlllHHHHHHHlgGggglHH.lll..HH....lgG..HH
            JlgGJJJHHJJlgGJJHHJHHHHHHHHlgGHHHHHHHlllHHHHHHgHHHlgGHHgGgHHGGGHHHHHH...................................JJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHGggHHlgG..HH....GGG..HH
            JlgGJJJHHJJlgGJJHHHHJHHHHHHlgGHHHHHHHlgGHHHHHHHHHHlgGHGHHHGHlllHHHHHHH.................................JJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHGGGHHHGHgllgG..HH....lll..HH
            JlgGJJJHHJJlgGJJHHHJJHHJJHHlgGllHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHH...............................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlllHHHHHHglgG..HH....lgG..HH
            JlgGJJJHHJJlgGHHHHJJJHHJJJJlgGHgglHHHlgGHHHlHHHHHllgGHHHHHHHlgGHHHHHHHH.............................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHHHHHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgG..HH....lgG..HH
            JlgGllJHHJJlgGHJHHJJJHHJJJJlgGHHGggHHlgGHHHglHHHlglgGHHHHHHHlgGHHHHHHHHH...........................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHHHHlllgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgG..HH....lgG..HH
            JlgGJggHHJJlgGJJHHJJJHHJJJJGGGHJJGHgllgGHHHHggHggHlgGHHHHHHHlgGHHHHHHHHHH........................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHHHlggHlgGHHHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGH.HH....lgG..HH
            JlgGJJGHHJJlgGJJHHJJJHHJJJJlllHJJJJJglgGHHHHHgGgHHGGGHHHHHHHlgGHHHHHHHHHH......................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHggGHHlgGHHHHHHHHHHlgGllHHHHHlgGHHHHHHHlgGllHH....lgG..HH
            JGGGJJJHHglGGGJJHHJJJHHJJJJlgGHJJJJJHlgGHHHHGHHHGHlllHHHHHHHlgGHHHHHHHHHHH...................JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJlgJGHHHGGGHHHHHHHHHHlgGHgglHHHlgGHHHHHHHlgGHgHH....lgG..HH
            HlllJJHHHJglllJJHHJJJHHJJJJlgGHJJJJJHlgGHHHHHHHHHHlgGHHHHHHHlgGllHHHHHHHHHH...............JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJgJJJJHHlllHHHHHHHHHHlgGHHGggHHlgGHHHHHHHlgGHHHHg...lgG..HH
            HHgGJHHHHJJlgGJJHHJJJHHHHJJlgGHJJJJJHlgGJHHHHHHHHHlgGHHHHHHHlgGHgglHHHHHHHHH............JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGHHHHHHHHHHGGGHHHGHgllgGHHHHHHHGGGHHHH.gl.lgG.JHH
            JHHGHHJHHJJlgGJJHHJJJHHJHHHlgGHJJJJJHGGGJJJHHHHHHHlgGHHHHHHHlgGHHGggHHHHHHHH.........JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJHHHHHHHHHlllHHHHHHglgGHHHHHHHlllHHHHH.g.lgGJJHH
            JlHHHJJHHJJlgGJJHHJJJHHJJHHlgGHJJJJJHlllJJJJHHHHHHlgGHHHHHHHGGGHHHGHglHHHHHHH.....JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHHHHHHHlgGHHHHHHHlgGHHHHHHHlgGHHHHHH..GGGJJHH
            JHgGJHJHHJJlgGJJHHJJJHHJJJHlgGHJJJJJHlgGJJJJHHHHHHlgGHHHHHHHlllHHHHHHgHHHHHHHH..JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJHHHHlgGHHHHHHHGGGHHHHHHHlgGHHHHHH..lllHHHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJHHHlgGHHHHHHHlgGHHHHHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJJHHHlgGHHHHHHHlllHHHHHHHlgGHHHHHHHJlHHHJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJHHlgGHHHHHHHlgGHHHHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHHJHHJHlgGHHHHHHHlgGHHHHHHHlgGHHHHHJJJHHHJJHH
            JlgGJJJHHlllgGJJHHJJJHHJJJJlgGHJJJJJHlgGJJJJHHJJJHlgGHHHHHHHlgGHHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJlJJJJHllgGJJHHHHHJJHlgGHHHHHHHlgGHHHHHHHlgGHHHHJJHHlHGJJHH
            JlgGJJJHHgJlgGJJHHJJJHHJJJJGGGHJJJJJHlgGJJJJHHJJJJlgGHHHHHHHlgGHHHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJglJJJlglgGJJHHJJJHJHlgGHHHHHHHlgGHHHHHHHlgGHHHHJJHJlgGJJHH
            JlgGJJgHHJJlgGJJHHJJJHHJJJJlllHJJJJJHlgGJJJJHHJJJJGGGHHHHHHHlgGHHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJggJggHlgGJHHHJJJJJHlgGJHHHHHHlgGHHHHHHHlgGHHHHJJJJlgGJJHH
            JGGGlgJHHJJGGGJJHHJJJHHJJJJlgGlJJJJJllgGJJJJHHJJJJlllHHHHHHHlgGHHHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJgGgHHGGGHHHHJJJJJHlgGJJJHHHHlgGHHHHHHHlgGJJHHJJJJlgGJJHH
            JlllgJJHHJJlllJJHHJJJHHJJJJlgGglJJJlglgGJJJJHHJJJJlgGHHHHHHHlgGHHHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJGJJJGHlllHJHHJJJJJHlgGJJJJHHHlgGHHHHHHHlgGJJHHJJJJlgGJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHggJggHlgGJJJJHHJJJJlgGHJJHHHHlgGHHHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGJJHHJJJJJHGGGJJJJHHHlgGHHHHHHHGGGJJHHJJJJlgGJJHH
            JlgGJJJHHJJlgGJJHHJJJHHJJJJlgGHJgGgJHGGGJJJJHHJJJJlgGHJJJHHHlgGHJHHJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJHHlgGHJHHJJJJJHlllJJJJHHJlgGHHHHJJJlllJJHHJJJJlgGJJHH
        """,
    )
}
