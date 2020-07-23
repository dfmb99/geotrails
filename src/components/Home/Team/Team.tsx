import React, {FC, useState} from 'react'
import {IdiomProps, idiomToProps} from "../../../store/appStore"
import './Team.css'
import {Avatar} from "@material-ui/core"
import {connect} from "react-redux";

interface IProps extends IdiomProps {
}

const Team: FC<IProps> = (props) => {

    const [isHover, setIsHover] = useState<boolean[]>([false, false, false, false, false])

    const hover = (index: number, value: boolean) => {
        let tmp: boolean[] = [...isHover]
        tmp[index] = value
        setIsHover(tmp)
    }

    const goto = (url: string) => {
        window.open(url, '_blank')
    }

    return (
        <div className='faces-flex'>
            <span onMouseEnter={() => hover(0, true)} onMouseLeave={() => hover(0, false)}
                  onClick={() => goto('https://github.com/dfmb99')}>
                <Avatar className={isHover[0] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Daniel.jpg')}/>
            </span>
            <span onMouseEnter={() => hover(1, true)} onMouseLeave={() => hover(1, false)}
                  onClick={() => goto('https://github.com/GoncaloAC')}>
                <Avatar className={isHover[1] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Gonçalo.jpg')}/>
            </span>
            <span onMouseEnter={() => hover(2, true)} onMouseLeave={() => hover(2, false)}
                  onClick={() => goto('https://github.com/ribeiro1505')}>
                <Avatar className={isHover[2] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Guilherme.jpg')}/>
            </span>
            <span onMouseEnter={() => hover(3, true)} onMouseLeave={() => hover(3, false)}
                  onClick={() => goto('https://github.com/jdmoliveira')}>
                <Avatar className={isHover[3] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Zé.jpg')}/>
            </span>
            <span onMouseEnter={() => hover(4, true)} onMouseLeave={() => hover(4, false)}
                  onClick={() => goto('https://github.com/matildelucas')}>
                <Avatar className={isHover[4] ? 'fadeOut' : 'fadeIn'} src={require('./../../../assets/Matilde.jpg')}/>
            </span>
        </div>
    )
}

export default connect(idiomToProps)(Team)
  