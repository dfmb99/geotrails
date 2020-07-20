import React, {FC, useRef, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './Home.css'
import {Collapse} from "@material-ui/core";
import Project from "./Project/Project";
import Team from "./Team/Team";
import Tech from "./Tech/Tech";
import FAQS from "./FAQS/FAQS";

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

const Home: FC<IProps> = (props) => {

    const teamRef = useRef(null)
    const techRef = useRef(null)
    const faqsRef = useRef(null)
    const [collapse, setCollapse] = useState<boolean[]>([false, false, false])

    const go = (ref: any, index: number) => {
        if(ref !== null)
            ref.current.scrollIntoView({behavior: 'smooth', block: 'start'})
        let vars: boolean[] = [...collapse]
        vars[index] = !vars[index]
        setCollapse(vars)
    }

    return (
        <div className='home-wrapper'>
            <div className='nav-bar-wrapper'>
                <p onClick={() => go(teamRef, 0)}>{props.idiom.home.team}</p>
                <p onClick={() => go(techRef, 1)}>{props.idiom.home.tech}</p>
                <p onClick={() => go(faqsRef, 2)}>{props.idiom.home.faqs}</p>
            </div>
            <Project/>
            <h2 onClick={() => go(null, 0)} className='home-h2-wrapper'>{props.idiom.home.team}</h2>
            <Collapse ref={teamRef} in={collapse[0]}>
                <Team/>
            </Collapse>
            <h2 onClick={() => go(null, 1)} className='home-h2-wrapper'>{props.idiom.home.tech}</h2>
            <Collapse ref={techRef} in={collapse[1]}>
                <Tech/>
            </Collapse>
            <h2 onClick={() => go(null, 2)} className='home-h2-wrapper'>{props.idiom.home.faqs}</h2>
            <Collapse ref={faqsRef} in={collapse[2]}>
                <FAQS/>
            </Collapse>
        </div>
    )
}

export default connect(idiomToProps)(withRouter(Home))
  