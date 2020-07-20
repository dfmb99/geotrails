import React, {FC, useState} from 'react'
import {IdiomProps, idiomToProps} from "../../../store/appStore"
import './Team.css'
import {Avatar} from "@material-ui/core"
import {connect} from "react-redux";

interface IProps extends IdiomProps {
}

const Team: FC<IProps> = (props) => {

    const [isHover, setIsHover] = useState<boolean[]>([false, false, false, false, false])

    const hoverHandler = (index: number, value: boolean) => {
        let tmp: boolean[] = [...isHover]
        tmp[index] = value
        setIsHover(tmp)
    }

    const goto = (url: string) => {
        window.open(url, '_blank')
    }

    return (
        <div className='faces-flex'>
            <span onMouseEnter={() => hoverHandler(0, true)} onMouseLeave={() => hoverHandler(0, false)}
                  onClick={() => goto('')}>
                <Avatar className={isHover[0] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Daniel.jpg')}/>
            </span>
            <span onMouseEnter={() => hoverHandler(1, true)} onMouseLeave={() => hoverHandler(1, false)}
                  onClick={() => goto('https://github.com/GoncaloAC')}>
                <Avatar className={isHover[1] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Gonçalo.jpg')}/>
            </span>
            <span onMouseEnter={() => hoverHandler(2, true)} onMouseLeave={() => hoverHandler(2, false)}
                  onClick={() => goto('')}>
                <Avatar className={isHover[2] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Guilherme.jpg')}/>
            </span>
            <span onMouseEnter={() => hoverHandler(3, true)} onMouseLeave={() => hoverHandler(3, false)}
                  onClick={() => goto('')}>
                <Avatar className={isHover[3] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Zé.jpg')}/>
            </span>
            <span onMouseEnter={() => hoverHandler(4, true)} onMouseLeave={() => hoverHandler(4, false)}
                  onClick={() => goto('')}>
                <Avatar className={isHover[4] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Matilde.jpg')}/>
            </span>
        </div>
    )
}

export default connect(idiomToProps)(Team)
  